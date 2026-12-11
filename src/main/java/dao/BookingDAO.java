package dao;

import model.Booking;
import model.Payment;
import utils.AppConstants;
import utils.DBUtils;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class BookingDAO {

    private static final Set<String> VALID_BOOKING_STATUSES = new HashSet<>(Arrays.asList(
            AppConstants.BOOKING_PENDING,
            AppConstants.BOOKING_CONFIRMED,
            AppConstants.BOOKING_REJECTED,
            AppConstants.BOOKING_CANCELLED,
            AppConstants.BOOKING_CHECKED_IN,
            AppConstants.BOOKING_COMPLETED,
            AppConstants.BOOKING_NO_SHOW,
            AppConstants.BOOKING_EXPIRED
    ));

    private static final Set<String> VALID_PAYMENT_METHODS = new HashSet<>(Arrays.asList(
            "Cash", "BankTransfer", "Card", "EWallet"
    ));

    private final NotificationDAO notificationDAO = new NotificationDAO();

    /**
     * DTO tinh toan chinh sach hoan tien coc theo moc ngay huy (Muc 3.6 - A1).
     */
    public static class CancellationQuote {
        private final long daysBeforeCheckIn;
        private final int refundPercent;
        private final double paidDeposit;
        private final double refundAmount;
        private final double forfeitedAmount;
        private final int fullRefundDays;
        private final int halfRefundDays;

        public CancellationQuote(long daysBeforeCheckIn, int refundPercent, double paidDeposit,
                                 double refundAmount, double forfeitedAmount, int fullRefundDays, int halfRefundDays) {
            this.daysBeforeCheckIn = daysBeforeCheckIn;
            this.refundPercent = refundPercent;
            this.paidDeposit = paidDeposit;
            this.refundAmount = refundAmount;
            this.forfeitedAmount = forfeitedAmount;
            this.fullRefundDays = fullRefundDays;
            this.halfRefundDays = halfRefundDays;
        }

        public long getDaysBeforeCheckIn() { return daysBeforeCheckIn; }
        public int getRefundPercent() { return refundPercent; }
        public double getPaidDeposit() { return paidDeposit; }
        public double getRefundAmount() { return refundAmount; }
        public double getForfeitedAmount() { return forfeitedAmount; }
        public int getFullRefundDays() { return fullRefundDays; }
        public int getHalfRefundDays() { return halfRefundDays; }
    }

    /**
     * Diem giao tiep chuan giua Nguoi A va Nguoi B (Muc 3.6, 3.7, 3.8).
     */
    public boolean updateStatus(int bookingId, String status) throws Exception {
        try (Connection conn = DBUtils.getConnection()) {
            return updateStatus(conn, bookingId, status);
        }
    }

    public boolean updateStatus(Connection conn, int bookingId, String status) throws Exception {
        if (!VALID_BOOKING_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Trang thai don dat phong khong hop le: " + status);
        }
        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, bookingId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Tu dong chuyen don Pending qua han giu cho 15 phut sang Expired,
     * giai phong phong va gui thong bao cho Customer (Muc 3.6 & 3.10).
     */
    public int expirePendingHolds() throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);
            int updated = expirePendingHolds(conn);
            conn.commit();
            return updated;
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public int expirePendingHolds(Connection conn) throws Exception {
        List<int[]> expiredTargets = new ArrayList<>();
        List<String> expiredCodes = new ArrayList<>();

        String findSql = "SELECT booking_id, customer_id, booking_code FROM bookings "
                       + "WHERE status = ? AND hold_expires_at IS NOT NULL AND hold_expires_at <= NOW()";
        try (PreparedStatement ps = conn.prepareStatement(findSql)) {
            ps.setString(1, AppConstants.BOOKING_PENDING);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    expiredTargets.add(new int[]{rs.getInt("booking_id"), rs.getInt("customer_id")});
                    expiredCodes.add(rs.getString("booking_code"));
                }
            }
        }

        if (expiredTargets.isEmpty()) {
            return 0;
        }

        String updSql = "UPDATE bookings SET status = ? "
                      + "WHERE status = ? AND hold_expires_at IS NOT NULL AND hold_expires_at <= NOW()";
        int updated;
        try (PreparedStatement ps = conn.prepareStatement(updSql)) {
            ps.setString(1, AppConstants.BOOKING_EXPIRED);
            ps.setString(2, AppConstants.BOOKING_PENDING);
            updated = ps.executeUpdate();
        }

        int holdMins = getIntPolicy(conn, "pending_hold_minutes", AppConstants.DEFAULT_HOLD_MINUTES);
        if (updated > 0) {
            for (int i = 0; i < expiredTargets.size(); i++) {
                int bookingId = expiredTargets.get(i)[0];
                int customerId = expiredTargets.get(i)[1];
                String code = expiredCodes.get(i);
                notificationDAO.createForCustomer(
                        conn,
                        customerId,
                        AppConstants.NOTIF_BOOKING,
                        "Đơn đặt phòng hết hiệu lực: " + code,
                        "Đơn đặt phòng " + code + " đã quá thời hạn tạm giữ chỗ " + holdMins
                                + " phút mà chưa được xác nhận nên đã tự động chuyển sang trạng thái Expired và giải phóng phòng.",
                        bookingId
                );
            }
        }

        // Tu dong het hieu luc cac don Confirmed qua han thanh toan coc (khi khong co giao dich coc Pending cho duyet)
        List<int[]> overdueTargets = new ArrayList<>();
        List<String> overdueCodes = new ArrayList<>();
        String findOverdueSql = "SELECT b.booking_id, b.customer_id, b.booking_code FROM bookings b "
                + "WHERE b.status = ? AND b.paid_deposit < b.required_deposit "
                + "  AND b.deposit_due_at IS NOT NULL AND b.deposit_due_at <= NOW() "
                + "  AND NOT EXISTS (SELECT 1 FROM payments p WHERE p.booking_id = b.booking_id "
                + "                  AND p.transaction_type = ? AND p.status = ?)";
        try (PreparedStatement ps = conn.prepareStatement(findOverdueSql)) {
            ps.setString(1, AppConstants.BOOKING_CONFIRMED);
            ps.setString(2, AppConstants.TX_DEPOSIT);
            ps.setString(3, AppConstants.TX_STATUS_PENDING);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    overdueTargets.add(new int[]{rs.getInt("booking_id"), rs.getInt("customer_id")});
                    overdueCodes.add(rs.getString("booking_code"));
                }
            }
        }

        if (!overdueTargets.isEmpty()) {
            String updOverdueSql = "UPDATE bookings SET status = ?, cancel_reason = ?, cancelled_at = NOW() "
                    + "WHERE booking_id = ? AND status = ?";
            try (PreparedStatement ps = conn.prepareStatement(updOverdueSql)) {
                for (int i = 0; i < overdueTargets.size(); i++) {
                    int bookingId = overdueTargets.get(i)[0];
                    int customerId = overdueTargets.get(i)[1];
                    String code = overdueCodes.get(i);
                    ps.setString(1, AppConstants.BOOKING_EXPIRED);
                    ps.setString(2, "Quá hạn thanh toán tiền cọc theo quy định");
                    ps.setInt(3, bookingId);
                    ps.setString(4, AppConstants.BOOKING_CONFIRMED);
                    if (ps.executeUpdate() > 0) {
                        updated++;
                        notificationDAO.createForCustomer(
                                conn,
                                customerId,
                                AppConstants.NOTIF_BOOKING,
                                "Đơn đặt phòng hết hiệu lực do quá hạn cọc: " + code,
                                "Đơn đặt phòng " + code + " đã quá thời hạn thanh toán tiền cọc nên hệ thống tự động chuyển sang Expired và giải phóng phòng.",
                                bookingId
                        );
                    }
                }
            }
        }
        return updated;
    }

    public Map<String, String> loadBookingPolicySummary() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("pending_hold_minutes", String.valueOf(AppConstants.DEFAULT_HOLD_MINUTES));
        map.put("deposit_rate", String.valueOf(AppConstants.DEFAULT_DEPOSIT_RATE));
        map.put("deposit_payment_hours", "24");
        map.put("cancel_full_refund_days", "3");
        map.put("cancel_half_refund_days", "1");
        map.put("noshow_wait_hours", "6");

        String sql = "SELECT policy_key, policy_value FROM system_policies";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("policy_key"), rs.getString("policy_value"));
            }
        }
        return map;
    }

    public CancellationQuote calculateCancellationQuote(Booking booking) throws Exception {
        try (Connection conn = DBUtils.getConnection()) {
            return calculateCancellationQuote(conn, booking);
        }
    }

    private CancellationQuote calculateCancellationQuote(Connection conn, Booking booking) {
        int fullDays = getIntPolicy(conn, "cancel_full_refund_days", 3);
        int halfDays = getIntPolicy(conn, "cancel_half_refund_days", 1);

        LocalDate today = LocalDate.now();
        LocalDate checkIn = booking.getCheckInDate().toLocalDate();
        long daysBefore = ChronoUnit.DAYS.between(today, checkIn);

        int refundPercent;
        if (daysBefore >= fullDays) {
            refundPercent = 100;
        } else if (daysBefore >= halfDays) {
            refundPercent = 50;
        } else {
            refundPercent = 0;
        }

        double paidDeposit = Math.max(0.0, booking.getPaidDeposit());
        double refundAmount = Math.round(paidDeposit * (refundPercent / 100.0));
        double forfeitedAmount = Math.max(0.0, paidDeposit - refundAmount);

        return new CancellationQuote(daysBefore, refundPercent, paidDeposit, refundAmount, forfeitedAmount, fullDays, halfDays);
    }

    public Booking findById(int bookingId) throws Exception {
        String sql = baseSelectSql() + " WHERE b.booking_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Booking findByIdAndCustomerId(int bookingId, int customerId) throws Exception {
        String sql = baseSelectSql() + " WHERE b.booking_id = ? AND b.customer_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ps.setInt(2, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Booking> findByCustomerId(int customerId, String keyword, String status) throws Exception {
        return findByCustomerId(customerId, keyword, status, null, null);
    }

    public List<Booking> findByCustomerId(int customerId, String keyword, String status, Date checkInFrom, Date checkInTo) throws Exception {
        List<Booking> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder(baseSelectSql() + " WHERE b.customer_id = ? ");
        List<Object> params = new ArrayList<>();
        params.add(customerId);

        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = "%" + keyword.trim() + "%";
            sb.append(" AND (b.booking_code LIKE ? OR rt.type_name LIKE ?) ");
            params.add(kw);
            params.add(kw);
        }
        if (status != null && !status.trim().isEmpty()) {
            sb.append(" AND b.status = ? ");
            params.add(status.trim());
        }
        if (checkInFrom != null) {
            sb.append(" AND b.check_out_date >= ? ");
            params.add(checkInFrom);
        }
        if (checkInTo != null) {
            sb.append(" AND b.check_in_date <= ? ");
            params.add(checkInTo);
        }
        sb.append(" ORDER BY b.created_at DESC");

        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Booking> search(String keyword, String status, String source, Date checkInFrom, Date checkInTo) throws Exception {
        List<Booking> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder(baseSelectSql() + " WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = "%" + keyword.trim() + "%";
            sb.append(" AND (b.booking_code LIKE ? OR c.full_name LIKE ? OR c.phone LIKE ? OR rt.type_name LIKE ?) ");
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (status != null && !status.trim().isEmpty()) {
            if ("OVERDUE_DEPOSIT".equals(status.trim())) {
                sb.append(" AND b.status = 'Confirmed' AND b.paid_deposit < b.required_deposit AND b.deposit_due_at IS NOT NULL AND b.deposit_due_at < NOW() ");
            } else {
                sb.append(" AND b.status = ? ");
                params.add(status.trim());
            }
        }
        if (source != null && !source.trim().isEmpty()) {
            sb.append(" AND b.booking_source = ? ");
            params.add(source.trim());
        }
        if (checkInFrom != null) {
            sb.append(" AND b.check_out_date >= ? ");
            params.add(checkInFrom);
        }
        if (checkInTo != null) {
            sb.append(" AND b.check_in_date <= ? ");
            params.add(checkInTo);
        }
        sb.append(" ORDER BY CASE WHEN b.status = 'Pending' THEN 0 WHEN b.status = 'Confirmed' THEN 1 ELSE 2 END, b.created_at DESC");

        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countByStatus(String status) throws Exception {
        String sql = "SELECT COUNT(*) FROM bookings WHERE status = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public Booking createOnlineBooking(int customerId, int roomTypeId, int roomQuantity, int guestCount,
                                       Date checkIn, Date checkOut, String specialRequests) throws Exception {
        return createBookingInternal(customerId, roomTypeId, roomQuantity, guestCount,
                checkIn, checkOut, specialRequests, AppConstants.SOURCE_ONLINE, null, false, null, null);
    }

    public Booking createWalkInBooking(int customerId, int roomTypeId, int roomQuantity, int guestCount,
                                       Date checkIn, Date checkOut, String specialRequests, int handledByUserId) throws Exception {
        return createBookingInternal(customerId, roomTypeId, roomQuantity, guestCount,
                checkIn, checkOut, specialRequests, AppConstants.SOURCE_WALK_IN, handledByUserId, false, null, null);
    }

    public Booking createWalkInBooking(int customerId, int roomTypeId, int roomQuantity, int guestCount,
                                       Date checkIn, Date checkOut, String specialRequests, int handledByUserId,
                                       boolean collectDepositNow, String paymentMethod, String referenceCode) throws Exception {
        return createBookingInternal(customerId, roomTypeId, roomQuantity, guestCount,
                checkIn, checkOut, specialRequests, AppConstants.SOURCE_WALK_IN, handledByUserId,
                collectDepositNow, paymentMethod, referenceCode);
    }

    private Booking createBookingInternal(int customerId, int roomTypeId, int roomQuantity, int guestCount,
                                          Date checkIn, Date checkOut, String specialRequests,
                                          String source, Integer handledByUserId,
                                          boolean collectDepositNow, String depositMethod, String referenceCode) throws Exception {
        if (checkIn == null || checkOut == null || !checkOut.toLocalDate().isAfter(checkIn.toLocalDate())) {
            throw new IllegalArgumentException("Ngày trả phòng phải sau ngày nhận phòng.");
        }
        if (roomQuantity <= 0 || guestCount <= 0) {
            throw new IllegalArgumentException("Số lượng phòng và số lượng khách phải lớn hơn 0.");
        }

        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            double basePrice = 0;
            int standardCapacity = 0;
            boolean active = false;
            String typeName = "";
            String lockSql = "SELECT type_name, base_price, standard_capacity, is_active FROM room_types WHERE room_type_id = ? FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                ps.setInt(1, roomTypeId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Không tìm thấy loại phòng đã chọn.");
                    }
                    typeName = rs.getString("type_name");
                    basePrice = rs.getDouble("base_price");
                    standardCapacity = rs.getInt("standard_capacity");
                    active = rs.getBoolean("is_active");
                }
            }

            if (!active) {
                throw new IllegalStateException("Loại phòng này hiện đã ngừng kinh doanh.");
            }
            if (standardCapacity * roomQuantity < guestCount) {
                throw new IllegalArgumentException("Số lượng phòng không đủ sức chứa cho " + guestCount + " khách (tối đa " + (standardCapacity * roomQuantity) + " khách).");
            }

            expirePendingHolds(conn);

            int available = countAvailableForType(conn, roomTypeId, checkIn, checkOut, null);
            if (available < roomQuantity) {
                throw new IllegalStateException("Chỉ còn " + available + " phòng trống cho loại phòng này trong khoảng thời gian đã chọn.");
            }

            int holdMinutes = getIntPolicy(conn, "pending_hold_minutes", AppConstants.DEFAULT_HOLD_MINUTES);
            double depositRate = getDoublePolicy(conn, "deposit_rate", AppConstants.DEFAULT_DEPOSIT_RATE);
            int depositHours = getIntPolicy(conn, "deposit_payment_hours", 24);

            long nights = ChronoUnit.DAYS.between(checkIn.toLocalDate(), checkOut.toLocalDate());
            double estimatedTotal = nights * basePrice * roomQuantity;
            double requiredDeposit = Math.round(estimatedTotal * depositRate);
            double paidDeposit = (AppConstants.SOURCE_WALK_IN.equals(source) && collectDepositNow && requiredDeposit > 0)
                    ? requiredDeposit : 0.0;

            String status = AppConstants.SOURCE_WALK_IN.equals(source)
                    ? AppConstants.BOOKING_CONFIRMED
                    : AppConstants.BOOKING_PENDING;

            String bookingCode = generateUniqueCode(conn);
            Timestamp now = new Timestamp(System.currentTimeMillis());
            Timestamp holdExpiresAt = AppConstants.BOOKING_PENDING.equals(status)
                    ? new Timestamp(now.getTime() + holdMinutes * 60_000L)
                    : null;
            Timestamp depositDueAt = AppConstants.BOOKING_CONFIRMED.equals(status)
                    ? new Timestamp(now.getTime() + depositHours * 3_600_000L)
                    : null;

            String insertSql = "INSERT INTO bookings (booking_code, customer_id, room_type_id, room_quantity, guest_count, "
                    + "booking_source, booking_date, check_in_date, check_out_date, special_requests, estimated_total, "
                    + "required_deposit, paid_deposit, hold_expires_at, deposit_due_at, status, handled_by) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            int newId = 0;
            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, bookingCode);
                ps.setInt(2, customerId);
                ps.setInt(3, roomTypeId);
                ps.setInt(4, roomQuantity);
                ps.setInt(5, guestCount);
                ps.setString(6, source);
                ps.setTimestamp(7, now);
                ps.setDate(8, checkIn);
                ps.setDate(9, checkOut);
                ps.setString(10, specialRequests);
                ps.setDouble(11, estimatedTotal);
                ps.setDouble(12, requiredDeposit);
                ps.setDouble(13, paidDeposit);
                ps.setTimestamp(14, holdExpiresAt);
                ps.setTimestamp(15, depositDueAt);
                ps.setString(16, status);
                if (handledByUserId != null) {
                    ps.setInt(17, handledByUserId);
                } else {
                    ps.setNull(17, Types.INTEGER);
                }
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        newId = keys.getInt(1);
                    }
                }
            }

            if (paidDeposit > 0) {
                String method = normalizePaymentMethod(depositMethod, "Cash");
                insertBookingPayment(conn, newId, customerId, AppConstants.TX_DEPOSIT, paidDeposit, method,
                        AppConstants.TX_STATUS_COMPLETED, referenceCode,
                        "Thu tiền cọc tại quầy khi tạo đơn " + bookingCode, handledByUserId);
            }

            if (AppConstants.BOOKING_PENDING.equals(status)) {
                notificationDAO.createForCustomer(
                        conn,
                        customerId,
                        AppConstants.NOTIF_BOOKING,
                        "Đã gửi yêu cầu đặt phòng " + bookingCode,
                        "Yêu cầu đặt " + roomQuantity + " phòng " + typeName + " (" + checkIn + " đến " + checkOut
                                + ") đang chờ lễ tân xác nhận và được tạm giữ chỗ trong " + holdMinutes
                                + " phút. Tiền cọc yêu cầu sau khi xác nhận: " + formatVnd(requiredDeposit) + ".",
                        newId
                );
            } else {
                notificationDAO.createForCustomer(
                        conn,
                        customerId,
                        AppConstants.NOTIF_BOOKING,
                        "Đơn đặt phòng tại quầy " + bookingCode + " đã xác nhận",
                        "Đơn đặt " + roomQuantity + " phòng " + typeName + " (" + checkIn + " đến " + checkOut + ") đã được tạo và xác nhận tại quầy.",
                        newId
                );
                if (paidDeposit > 0) {
                    notificationDAO.createForCustomer(
                            conn,
                            customerId,
                            AppConstants.NOTIF_DEPOSIT,
                            "Đã ghi nhận tiền cọc đơn " + bookingCode,
                            "Đã ghi nhận khoản đặt cọc " + formatVnd(paidDeposit) + " cho đơn " + bookingCode + ".",
                            newId
                    );
                }
            }

            conn.commit();
            return findById(newId);
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public void confirmBooking(int bookingId, int handledByUserId) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            Booking booking = null;
            String lockBookingSql = "SELECT booking_id, booking_code, customer_id, room_type_id, room_quantity, "
                    + "check_in_date, check_out_date, required_deposit, paid_deposit, hold_expires_at, status "
                    + "FROM bookings WHERE booking_id = ? FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(lockBookingSql)) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        booking = new Booking();
                        booking.setBookingId(rs.getInt("booking_id"));
                        booking.setBookingCode(rs.getString("booking_code"));
                        booking.setCustomerId(rs.getInt("customer_id"));
                        booking.setRoomTypeId(rs.getInt("room_type_id"));
                        booking.setRoomQuantity(rs.getInt("room_quantity"));
                        booking.setCheckInDate(rs.getDate("check_in_date"));
                        booking.setCheckOutDate(rs.getDate("check_out_date"));
                        booking.setRequiredDeposit(rs.getDouble("required_deposit"));
                        booking.setPaidDeposit(rs.getDouble("paid_deposit"));
                        booking.setHoldExpiresAt(rs.getTimestamp("hold_expires_at"));
                        booking.setStatus(rs.getString("status"));
                    }
                }
            }

            if (booking == null) {
                throw new IllegalArgumentException("Không tìm thấy đơn đặt phòng.");
            }
            if (!AppConstants.BOOKING_PENDING.equals(booking.getStatus())) {
                throw new IllegalStateException("Chỉ có thể xác nhận đơn đang ở trạng thái Pending.");
            }

            int holdMinutes = getIntPolicy(conn, "pending_hold_minutes", AppConstants.DEFAULT_HOLD_MINUTES);
            Timestamp now = new Timestamp(System.currentTimeMillis());
            if (booking.getHoldExpiresAt() != null && !booking.getHoldExpiresAt().after(now)) {
                updateStatus(conn, bookingId, AppConstants.BOOKING_EXPIRED);
                notificationDAO.createForCustomer(
                        conn,
                        booking.getCustomerId(),
                        AppConstants.NOTIF_BOOKING,
                        "Đơn đặt phòng hết hiệu lực: " + booking.getBookingCode(),
                        "Đơn " + booking.getBookingCode() + " đã quá thời hạn giữ chỗ " + holdMinutes + " phút và tự động chuyển sang Expired.",
                        bookingId
                );
                conn.commit();
                throw new IllegalStateException("Đơn đặt phòng đã quá thời hạn giữ chỗ " + holdMinutes + " phút và đã chuyển sang Expired.");
            }

            try (PreparedStatement psLockRt = conn.prepareStatement("SELECT room_type_id FROM room_types WHERE room_type_id = ? FOR UPDATE")) {
                psLockRt.setInt(1, booking.getRoomTypeId());
                psLockRt.executeQuery();
            }

            expirePendingHolds(conn);
            int availableExcludingSelf = countAvailableForType(
                    conn, booking.getRoomTypeId(), booking.getCheckInDate(), booking.getCheckOutDate(), bookingId);
            if (availableExcludingSelf < booking.getRoomQuantity()) {
                throw new IllegalStateException("Không đủ phòng trống khả dụng để xác nhận đơn (cần "
                        + booking.getRoomQuantity() + ", còn " + availableExcludingSelf + ").");
            }

            int depositHours = getIntPolicy(conn, "deposit_payment_hours", 24);
            Timestamp depositDueAt = new Timestamp(now.getTime() + depositHours * 3_600_000L);

            String updSql = "UPDATE bookings SET status = ?, hold_expires_at = NULL, deposit_due_at = ?, handled_by = ? "
                          + "WHERE booking_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updSql)) {
                ps.setString(1, AppConstants.BOOKING_CONFIRMED);
                ps.setTimestamp(2, depositDueAt);
                ps.setInt(3, handledByUserId);
                ps.setInt(4, bookingId);
                ps.executeUpdate();
            }

            notificationDAO.createForCustomer(
                    conn,
                    booking.getCustomerId(),
                    AppConstants.NOTIF_BOOKING,
                    "Đơn đặt phòng " + booking.getBookingCode() + " đã được xác nhận",
                    "Đơn đặt phòng " + booking.getBookingCode() + " (" + booking.getCheckInDate() + " đến "
                            + booking.getCheckOutDate() + ") đã được lễ tân xác nhận.",
                    bookingId
            );

            int depositPct = (int) Math.round(getDoublePolicy(conn, "deposit_rate", AppConstants.DEFAULT_DEPOSIT_RATE) * 100);
            if (booking.getPaidDeposit() < booking.getRequiredDeposit()) {
                notificationDAO.createForCustomer(
                        conn,
                        booking.getCustomerId(),
                        AppConstants.NOTIF_DEPOSIT,
                        "Yêu cầu đặt cọc đơn " + booking.getBookingCode(),
                        "Vui lòng hoàn tất thanh toán tiền cọc " + formatVnd(booking.getRequiredDeposit() - booking.getPaidDeposit())
                                + " (" + depositPct + "% tổng tiền phòng dự kiến) trước " + depositDueAt.toString().substring(0, 16)
                                + " để đảm bảo giữ chỗ.",
                        bookingId
                );
            }

            conn.commit();
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public void rejectBooking(int bookingId, String reason, int handledByUserId) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            String status = null;
            int customerId = 0;
            String bookingCode = null;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT customer_id, booking_code, status FROM bookings WHERE booking_id = ? FOR UPDATE")) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        customerId = rs.getInt("customer_id");
                        bookingCode = rs.getString("booking_code");
                        status = rs.getString("status");
                    }
                }
            }
            if (status == null) {
                throw new IllegalArgumentException("Không tìm thấy đơn đặt phòng.");
            }
            if (!AppConstants.BOOKING_PENDING.equals(status)) {
                throw new IllegalStateException("Chỉ có thể từ chối đơn đang ở trạng thái Pending.");
            }

            String sql = "UPDATE bookings SET status = ?, cancel_reason = ?, handled_by = ?, hold_expires_at = NULL WHERE booking_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, AppConstants.BOOKING_REJECTED);
                ps.setString(2, truncate(reason, 255));
                ps.setInt(3, handledByUserId);
                ps.setInt(4, bookingId);
                ps.executeUpdate();
            }

            cancelPendingDepositPayments(conn, bookingId, "Đơn đặt phòng bị từ chối");

            notificationDAO.createForCustomer(
                    conn,
                    customerId,
                    AppConstants.NOTIF_BOOKING,
                    "Đơn đặt phòng " + bookingCode + " bị từ chối",
                    "Rất tiếc, đơn đặt phòng " + bookingCode + " không được chấp nhận. Lý do: " + reason + ".",
                    bookingId
            );

            conn.commit();
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Customer gui giao dich thanh toan dat coc 20% online (tao ban ghi payments o trang thai Pending cho Staff xac nhan).
     */
    public String submitOnlineDeposit(int bookingId, int customerId, double amount, String paymentMethod,
                                      String referenceCode, String notes) throws Exception {
        if (amount <= 0) {
            throw new IllegalArgumentException("Số tiền đặt cọc phải lớn hơn 0.");
        }
        String method = normalizePaymentMethod(paymentMethod, "BankTransfer");
        if ("Cash".equals(method)) {
            method = "BankTransfer";
        }

        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            Booking booking = lockBookingRow(conn, bookingId);
            if (booking == null) {
                throw new IllegalArgumentException("Không tìm thấy đơn đặt phòng.");
            }
            if (booking.getCustomerId() != customerId) {
                throw new SecurityException("Bạn không có quyền đặt cọc cho đơn đặt phòng này.");
            }
            if (!AppConstants.BOOKING_CONFIRMED.equals(booking.getStatus())) {
                throw new IllegalStateException("Chỉ có thể thanh toán cọc khi đơn đã được xác nhận (Confirmed).");
            }
            double remainingRequired = Math.max(0.0, booking.getRequiredDeposit() - booking.getPaidDeposit());
            if (remainingRequired <= 0.01) {
                throw new IllegalStateException("Đơn đặt phòng này đã hoàn tất thanh toán tiền cọc yêu cầu.");
            }
            double maxAllowable = Math.max(0.0, booking.getEstimatedTotal() - booking.getPaidDeposit());
            if (amount > maxAllowable + 0.01) {
                throw new IllegalArgumentException("Số tiền cọc không được vượt quá phần tiền còn lại (" + formatVnd(maxAllowable) + ").");
            }
            if (hasPendingDepositPayment(conn, bookingId)) {
                throw new IllegalStateException("Đơn này đang có một giao dịch đặt cọc chờ lễ tân xác nhận.");
            }

            String fullNotes = (notes != null && !notes.trim().isEmpty())
                    ? notes.trim()
                    : ("Khách hàng thanh toán cọc online cho đơn " + booking.getBookingCode());

            String payCode = insertBookingPayment(
                    conn, bookingId, customerId, AppConstants.TX_DEPOSIT, amount, method,
                    AppConstants.TX_STATUS_PENDING, referenceCode, fullNotes, null
            );

            notificationDAO.createForCustomer(
                    conn,
                    customerId,
                    AppConstants.NOTIF_DEPOSIT,
                    "Đã tiếp nhận yêu cầu đặt cọc " + booking.getBookingCode(),
                    "Giao dịch đặt cọc " + payCode + " số tiền " + formatVnd(amount) + " (" + method
                            + ") đã được gửi và đang chờ nhân viên lễ tân xác nhận.",
                    bookingId
            );

            conn.commit();
            return payCode;
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Staff/Admin ghi nhan truc tiep tien coc tai quay (Completed ngay).
     */
    public String recordDirectDeposit(int bookingId, double amount, String paymentMethod, String referenceCode,
                                      String notes, int staffUserId) throws Exception {
        if (amount <= 0) {
            throw new IllegalArgumentException("Số tiền đặt cọc phải lớn hơn 0.");
        }
        String method = normalizePaymentMethod(paymentMethod, "Cash");

        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            Booking booking = lockBookingRow(conn, bookingId);
            if (booking == null) {
                throw new IllegalArgumentException("Không tìm thấy đơn đặt phòng.");
            }
            if (!AppConstants.BOOKING_CONFIRMED.equals(booking.getStatus())) {
                throw new IllegalStateException("Chỉ có thể ghi nhận cọc cho đơn ở trạng thái Confirmed.");
            }
            double maxAllowable = Math.max(0.0, booking.getEstimatedTotal() - booking.getPaidDeposit());
            if (amount > maxAllowable + 0.01) {
                throw new IllegalArgumentException("Số tiền cọc vượt quá tổng tiền dự kiến còn lại (" + formatVnd(maxAllowable) + ").");
            }

            String fullNotes = (notes != null && !notes.trim().isEmpty())
                    ? notes.trim()
                    : ("Thu tiền cọc trực tiếp tại quầy cho đơn " + booking.getBookingCode());

            String payCode = insertBookingPayment(
                    conn, bookingId, booking.getCustomerId(), AppConstants.TX_DEPOSIT, amount, method,
                    AppConstants.TX_STATUS_COMPLETED, referenceCode, fullNotes, staffUserId
            );

            double newPaid = booking.getPaidDeposit() + amount;
            try (PreparedStatement ps = conn.prepareStatement("UPDATE bookings SET paid_deposit = ?, handled_by = ? WHERE booking_id = ?")) {
                ps.setDouble(1, newPaid);
                ps.setInt(2, staffUserId);
                ps.setInt(3, bookingId);
                ps.executeUpdate();
            }

            notificationDAO.createForCustomer(
                    conn,
                    booking.getCustomerId(),
                    AppConstants.NOTIF_DEPOSIT,
                    "Xác nhận tiền cọc đơn " + booking.getBookingCode(),
                    "Khách sạn đã ghi nhận khoản đặt cọc " + formatVnd(amount) + " (mã " + payCode
                            + "). Tổng cọc đã thanh toán: " + formatVnd(newPaid) + ".",
                    bookingId
            );

            conn.commit();
            return payCode;
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Staff/Admin xac nhan giao dich dat coc Pending do Customer gui online.
     */
    public void confirmDepositPayment(int paymentId, int staffUserId) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            Payment pay = lockPaymentRow(conn, paymentId);
            if (pay == null) {
                throw new IllegalArgumentException("Không tìm thấy giao dịch.");
            }
            if (!AppConstants.TX_DEPOSIT.equals(pay.getTransactionType()) || !AppConstants.TX_STATUS_PENDING.equals(pay.getStatus())) {
                throw new IllegalStateException("Chỉ có thể xác nhận giao dịch đặt cọc đang ở trạng thái Pending.");
            }
            if (pay.getBookingId() == null) {
                throw new IllegalStateException("Giao dịch không gắn với đơn đặt phòng hợp lệ.");
            }

            Booking booking = lockBookingRow(conn, pay.getBookingId());
            if (booking == null) {
                throw new IllegalArgumentException("Không tìm thấy đơn đặt phòng liên quan.");
            }
            if (!AppConstants.BOOKING_CONFIRMED.equals(booking.getStatus())
                    && !AppConstants.BOOKING_CHECKED_IN.equals(booking.getStatus())) {
                throw new IllegalStateException("Đơn đặt phòng không còn ở trạng thái hợp lệ để xác nhận cọc.");
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE payments SET status = ?, confirmed_by = ?, payment_time = NOW() WHERE payment_id = ?")) {
                ps.setString(1, AppConstants.TX_STATUS_COMPLETED);
                ps.setInt(2, staffUserId);
                ps.setInt(3, paymentId);
                ps.executeUpdate();
            }

            double newPaid = booking.getPaidDeposit() + pay.getAmount();
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE bookings SET paid_deposit = ?, handled_by = ? WHERE booking_id = ?")) {
                ps.setDouble(1, newPaid);
                ps.setInt(2, staffUserId);
                ps.setInt(3, booking.getBookingId());
                ps.executeUpdate();
            }

            notificationDAO.createForCustomer(
                    conn,
                    booking.getCustomerId(),
                    AppConstants.NOTIF_DEPOSIT,
                    "Xác nhận tiền cọc thành công: " + booking.getBookingCode(),
                    "Giao dịch đặt cọc " + pay.getPaymentCode() + " số tiền " + formatVnd(pay.getAmount())
                            + " cho đơn " + booking.getBookingCode() + " đã được xác nhận thành công.",
                    booking.getBookingId()
            );

            conn.commit();
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Staff/Admin tu choi giao dich dat coc Pending (vi du chua nhan duoc chuyen khoan).
     */
    public void rejectDepositPayment(int paymentId, String reason, int staffUserId) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            Payment pay = lockPaymentRow(conn, paymentId);
            if (pay == null) {
                throw new IllegalArgumentException("Không tìm thấy giao dịch.");
            }
            if (!AppConstants.TX_DEPOSIT.equals(pay.getTransactionType()) || !AppConstants.TX_STATUS_PENDING.equals(pay.getStatus())) {
                throw new IllegalStateException("Chỉ có thể từ chối giao dịch đặt cọc đang ở trạng thái Pending.");
            }

            String safeReason = (reason != null && !reason.trim().isEmpty()) ? reason.trim() : "Chưa đối soát được giao dịch";
            String updSql = "UPDATE payments SET status = ?, confirmed_by = ?, notes = LEFT(CONCAT_WS(' | ', notes, ?), 255) WHERE payment_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updSql)) {
                ps.setString(1, AppConstants.TX_STATUS_FAILED);
                ps.setInt(2, staffUserId);
                ps.setString(3, "Từ chối: " + safeReason);
                ps.setInt(4, paymentId);
                ps.executeUpdate();
            }

            if (pay.getBookingId() != null) {
                String bCode = findBookingCode(conn, pay.getBookingId());
                String code = bCode != null ? bCode : ("#" + pay.getBookingId());
                notificationDAO.createForCustomer(
                        conn,
                        pay.getCustomerId(),
                        AppConstants.NOTIF_DEPOSIT,
                        "Giao dịch đặt cọc chưa được xác nhận: " + code,
                        "Giao dịch " + pay.getPaymentCode() + " (" + formatVnd(pay.getAmount()) + ") chưa được xác nhận. Lý do: "
                                + safeReason + ". Vui lòng kiểm tra và thực hiện lại.",
                        pay.getBookingId()
                );
            }

            conn.commit();
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Staff/Admin xac nhan da hoan tien coc (giao dich Refund Pending -> Completed).
     */
    public void confirmRefundPayment(int paymentId, String paymentMethod, String referenceCode,
                                     String notes, int staffUserId) throws Exception {
        String method = normalizePaymentMethod(paymentMethod, "BankTransfer");
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            Payment pay = lockPaymentRow(conn, paymentId);
            if (pay == null) {
                throw new IllegalArgumentException("Không tìm thấy giao dịch hoàn tiền.");
            }
            if (!AppConstants.TX_REFUND.equals(pay.getTransactionType()) || !AppConstants.TX_STATUS_PENDING.equals(pay.getStatus())) {
                throw new IllegalStateException("Chỉ có thể xác nhận giao dịch hoàn tiền đang ở trạng thái Pending.");
            }

            String extraNote = (notes != null && !notes.trim().isEmpty()) ? notes.trim() : "Đã chuyển hoàn tiền cọc";
            String updSql = "UPDATE payments SET status = ?, payment_method = ?, reference_code = COALESCE(?, reference_code), "
                          + "confirmed_by = ?, payment_time = NOW(), notes = LEFT(CONCAT_WS(' | ', notes, ?), 255) WHERE payment_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updSql)) {
                ps.setString(1, AppConstants.TX_STATUS_COMPLETED);
                ps.setString(2, method);
                ps.setString(3, (referenceCode != null && !referenceCode.trim().isEmpty()) ? truncate(referenceCode.trim(), 50) : null);
                ps.setInt(4, staffUserId);
                ps.setString(5, extraNote);
                ps.setInt(6, paymentId);
                ps.executeUpdate();
            }

            if (pay.getBookingId() != null) {
                String bCode = findBookingCode(conn, pay.getBookingId());
                String code = bCode != null ? bCode : ("#" + pay.getBookingId());
                notificationDAO.createForCustomer(
                        conn,
                        pay.getCustomerId(),
                        AppConstants.NOTIF_CANCELLATION,
                        "Đã hoàn tiền cọc đơn " + code,
                        "Giao dịch hoàn tiền " + pay.getPaymentCode() + " số tiền " + formatVnd(pay.getAmount())
                                + " qua " + method + " đã được xác nhận hoàn tất.",
                        pay.getBookingId()
                );
            }

            conn.commit();
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public void cancelBooking(int bookingId, Integer requiredCustomerId, String reason, Integer handledByUserId) throws Exception {
        cancelBookingWithPolicy(bookingId, requiredCustomerId, reason, handledByUserId, false, "BankTransfer", null);
    }

    /**
     * Huy don dat phong kem tinh toan hoan tien / khau tru coc theo moc chinh sach (Muc 3.6 - A1).
     */
    public CancellationQuote cancelBookingWithPolicy(int bookingId, Integer requiredCustomerId, String reason,
                                                     Integer handledByUserId, boolean immediateRefundCompleted,
                                                     String refundMethod, String referenceCode) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            Booking booking = lockBookingRow(conn, bookingId);
            if (booking == null) {
                throw new IllegalArgumentException("Không tìm thấy đơn đặt phòng.");
            }
            if (requiredCustomerId != null && booking.getCustomerId() != requiredCustomerId) {
                throw new SecurityException("Bạn không có quyền hủy đơn đặt phòng này.");
            }
            if (!AppConstants.BOOKING_PENDING.equals(booking.getStatus())
                    && !AppConstants.BOOKING_CONFIRMED.equals(booking.getStatus())) {
                throw new IllegalStateException("Chỉ có thể hủy đơn ở trạng thái Pending hoặc Confirmed.");
            }

            CancellationQuote quote = calculateCancellationQuote(conn, booking);
            cancelPendingDepositPayments(conn, bookingId, "Đơn đặt phòng đã hủy");

            String policySummary = quote.getPaidDeposit() > 0
                    ? (" [Chính sách hủy: hoàn " + quote.getRefundPercent() + "% = " + formatVnd(quote.getRefundAmount())
                        + ", khấu trừ " + formatVnd(quote.getForfeitedAmount()) + "]")
                    : "";
            String finalReason = truncate((reason != null ? reason.trim() : "Hủy đơn đặt phòng") + policySummary, 255);

            String sql = "UPDATE bookings SET status = ?, cancel_reason = ?, cancelled_at = NOW(), hold_expires_at = NULL, "
                       + "handled_by = COALESCE(?, handled_by) WHERE booking_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, AppConstants.BOOKING_CANCELLED);
                ps.setString(2, finalReason);
                if (handledByUserId != null) {
                    ps.setInt(3, handledByUserId);
                } else {
                    ps.setNull(3, Types.INTEGER);
                }
                ps.setInt(4, bookingId);
                ps.executeUpdate();
            }

            if (quote.getRefundAmount() > 0) {
                String method = normalizePaymentMethod(refundMethod, "BankTransfer");
                String txStatus = (immediateRefundCompleted && handledByUserId != null)
                        ? AppConstants.TX_STATUS_COMPLETED
                        : AppConstants.TX_STATUS_PENDING;
                String refundNote = "Hoàn " + quote.getRefundPercent() + "% tiền cọc khi hủy đơn " + booking.getBookingCode()
                        + " (khấu trừ " + formatVnd(quote.getForfeitedAmount()) + ")";
                insertBookingPayment(
                        conn, bookingId, booking.getCustomerId(), AppConstants.TX_REFUND,
                        quote.getRefundAmount(), method, txStatus, referenceCode, refundNote,
                        immediateRefundCompleted ? handledByUserId : null
                );
            }

            String notifTitle;
            String notifContent;
            if (quote.getPaidDeposit() <= 0) {
                notifTitle = "Đã hủy đơn đặt phòng " + booking.getBookingCode();
                notifContent = "Đơn đặt phòng " + booking.getBookingCode() + " đã chuyển sang trạng thái Đã hủy (Cancelled). Số lượng phòng đã được giải phóng.";
            } else if (quote.getRefundAmount() > 0) {
                notifTitle = "Hủy đơn " + booking.getBookingCode() + " — Hoàn " + quote.getRefundPercent() + "% cọc";
                notifContent = "Đơn " + booking.getBookingCode() + " đã được hủy. Theo chính sách (hủy trước "
                        + quote.getDaysBeforeCheckIn() + " ngày), số tiền cọc được hoàn là " + formatVnd(quote.getRefundAmount())
                        + (immediateRefundCompleted ? " (đã xác nhận hoàn tiền)" : " (đang chờ lễ tân xác nhận hoàn tiền)")
                        + "; số tiền khấu trừ: " + formatVnd(quote.getForfeitedAmount()) + ".";
            } else {
                notifTitle = "Hủy đơn " + booking.getBookingCode() + " — Khấu trừ tiền cọc";
                notifContent = "Đơn " + booking.getBookingCode() + " đã được hủy trong ngày nhận phòng nên không áp dụng hoàn tiền cọc (khấu trừ "
                        + formatVnd(quote.getForfeitedAmount()) + " theo chính sách).";
            }

            notificationDAO.createForCustomer(
                    conn, booking.getCustomerId(), AppConstants.NOTIF_CANCELLATION, notifTitle, notifContent, bookingId
            );

            conn.commit();
            return quote;
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Xu ly khach khong den nhan phong (NoShow) - Muc 3.6 - A1.
     * Mac dinh khong hoan coc; chi Admin moi duoc chap thuan ngoai le hoan tien coc.
     */
    public void markNoShow(int bookingId, String reason, boolean adminExceptionRefund, double exceptionRefundAmount,
                           String refundMethod, String referenceCode, boolean isAdmin, int staffUserId) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            Booking booking = lockBookingRow(conn, bookingId);
            if (booking == null) {
                throw new IllegalArgumentException("Không tìm thấy đơn đặt phòng.");
            }
            if (!AppConstants.BOOKING_CONFIRMED.equals(booking.getStatus())) {
                throw new IllegalStateException("Chỉ có thể xử lý NoShow cho đơn đang ở trạng thái Confirmed.");
            }
            int waitHours = getIntPolicy(conn, "noshow_wait_hours", 6);
            LocalDateTime earliestNoShow = booking.getCheckInDate().toLocalDate().atStartOfDay().plusHours(waitHours);
            if (LocalDateTime.now().isBefore(earliestNoShow)) {
                throw new IllegalStateException("Chỉ được xử lý NoShow sau thời hạn chờ " + waitHours
                        + " giờ kể từ ngày nhận phòng dự kiến (" + booking.getCheckInDate() + ").");
            }
            if (adminExceptionRefund || exceptionRefundAmount > 0) {
                if (!isAdmin) {
                    throw new SecurityException("Chỉ Admin mới có quyền phê duyệt hoàn tiền ngoại lệ cho trường hợp NoShow.");
                }
                if (booking.getPaidDeposit() <= 0) {
                    throw new IllegalStateException("Đơn này chưa có tiền cọc để hoàn ngoại lệ.");
                }
                if (exceptionRefundAmount <= 0 || exceptionRefundAmount > booking.getPaidDeposit() + 0.01) {
                    throw new IllegalArgumentException("Số tiền hoàn ngoại lệ phải > 0 và <= tiền cọc đã đóng (" + formatVnd(booking.getPaidDeposit()) + ").");
                }
            }

            cancelPendingDepositPayments(conn, bookingId, "Đơn chuyển sang NoShow");

            String baseReason = (reason != null && !reason.trim().isEmpty())
                    ? reason.trim()
                    : "Khách không đến nhận phòng sau thời hạn chờ quy định";
            String depositNote = booking.getPaidDeposit() > 0
                    ? ((isAdmin && adminExceptionRefund && exceptionRefundAmount > 0)
                        ? (" [NoShow - Admin ngoại lệ hoàn " + formatVnd(exceptionRefundAmount)
                            + ", khấu trừ " + formatVnd(Math.max(0, booking.getPaidDeposit() - exceptionRefundAmount)) + "]")
                        : (" [NoShow - Khấu trừ toàn bộ tiền cọc " + formatVnd(booking.getPaidDeposit()) + "]"))
                    : "";

            String updSql = "UPDATE bookings SET status = ?, cancel_reason = ?, cancelled_at = NOW(), handled_by = ? WHERE booking_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updSql)) {
                ps.setString(1, AppConstants.BOOKING_NO_SHOW);
                ps.setString(2, truncate(baseReason + depositNote, 255));
                ps.setInt(3, staffUserId);
                ps.setInt(4, bookingId);
                ps.executeUpdate();
            }

            if (isAdmin && adminExceptionRefund && exceptionRefundAmount > 0) {
                String method = normalizePaymentMethod(refundMethod, "BankTransfer");
                insertBookingPayment(
                        conn, bookingId, booking.getCustomerId(), AppConstants.TX_REFUND,
                        exceptionRefundAmount, method, AppConstants.TX_STATUS_COMPLETED, referenceCode,
                        "Hoàn tiền ngoại lệ NoShow (Admin phê duyệt): " + baseReason, staffUserId
                );
            }

            String notifContent;
            if (booking.getPaidDeposit() <= 0) {
                notifContent = "Đơn đặt phòng " + booking.getBookingCode() + " đã được ghi nhận trạng thái Không đến (NoShow) và giải phóng phòng.";
            } else if (isAdmin && adminExceptionRefund && exceptionRefundAmount > 0) {
                notifContent = "Đơn " + booking.getBookingCode() + " được ghi nhận NoShow. Admin đã phê duyệt ngoại lệ hoàn "
                        + formatVnd(exceptionRefundAmount) + " tiền cọc.";
            } else {
                notifContent = "Đơn " + booking.getBookingCode() + " được ghi nhận NoShow. Theo chính sách, khoản tiền cọc "
                        + formatVnd(booking.getPaidDeposit()) + " không được hoàn lại.";
            }

            notificationDAO.createForCustomer(
                    conn,
                    booking.getCustomerId(),
                    AppConstants.NOTIF_CANCELLATION,
                    "Thông báo NoShow đơn " + booking.getBookingCode(),
                    notifContent,
                    bookingId
            );

            conn.commit();
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Admin phe duyet hoan tien ngoai le cho don da o trang thai NoShow (Muc 3.6 - A1).
     */
    public void approveNoShowExceptionRefund(int bookingId, double refundAmount, String refundMethod,
                                             String referenceCode, String reason, int adminUserId) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            Booking booking = lockBookingRow(conn, bookingId);
            if (booking == null) {
                throw new IllegalArgumentException("Không tìm thấy đơn đặt phòng.");
            }
            if (!AppConstants.BOOKING_NO_SHOW.equals(booking.getStatus())) {
                throw new IllegalStateException("Chỉ áp dụng ngoại lệ cho đơn đang ở trạng thái NoShow.");
            }
            if (booking.getPaidDeposit() <= 0) {
                throw new IllegalStateException("Đơn này chưa có tiền cọc đã thanh toán.");
            }

            double alreadyRefunded = sumActiveRefundsForBooking(conn, bookingId);
            double remainingRefundable = Math.max(0.0, booking.getPaidDeposit() - alreadyRefunded);
            if (refundAmount <= 0 || refundAmount > remainingRefundable + 0.01) {
                throw new IllegalArgumentException("Số tiền hoàn ngoại lệ phải > 0 và <= " + formatVnd(remainingRefundable) + ".");
            }

            String method = normalizePaymentMethod(refundMethod, "BankTransfer");
            String safeReason = (reason != null && !reason.trim().isEmpty()) ? reason.trim() : "Admin chấp thuận hoàn cọc ngoại lệ";
            insertBookingPayment(
                    conn, bookingId, booking.getCustomerId(), AppConstants.TX_REFUND,
                    refundAmount, method, AppConstants.TX_STATUS_COMPLETED, referenceCode,
                    "Hoàn tiền ngoại lệ NoShow (Admin phê duyệt): " + safeReason, adminUserId
            );

            notificationDAO.createForCustomer(
                    conn,
                    booking.getCustomerId(),
                    AppConstants.NOTIF_CANCELLATION,
                    "Admin duyệt hoàn tiền ngoại lệ đơn " + booking.getBookingCode(),
                    "Yêu cầu ngoại lệ cho đơn NoShow " + booking.getBookingCode() + " đã được Admin phê duyệt hoàn "
                            + formatVnd(refundAmount) + ". Lý do: " + safeReason + ".",
                    bookingId
            );

            conn.commit();
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public List<Payment> findPaymentsByBookingId(int bookingId) throws Exception {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT p.*, c.full_name AS customer_name "
                   + "FROM payments p JOIN customers c ON p.customer_id = c.customer_id "
                   + "WHERE p.booking_id = ? ORDER BY p.payment_time DESC, p.payment_id DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPaymentRow(rs));
                }
            }
        }
        return list;
    }

    public List<Payment> findBookingPayments(String txType, String status) throws Exception {
        List<Payment> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder(
                "SELECT p.*, c.full_name AS customer_name "
              + "FROM payments p "
              + "JOIN customers c ON p.customer_id = c.customer_id "
              + "WHERE p.booking_id IS NOT NULL AND p.transaction_type IN ('Deposit', 'Refund') "
        );
        List<Object> params = new ArrayList<>();
        if (txType != null && !txType.trim().isEmpty()) {
            sb.append(" AND p.transaction_type = ? ");
            params.add(txType.trim());
        }
        if (status != null && !status.trim().isEmpty()) {
            sb.append(" AND p.status = ? ");
            params.add(status.trim());
        }
        sb.append(" ORDER BY CASE WHEN p.status = 'Pending' THEN 0 ELSE 1 END, p.payment_time DESC, p.payment_id DESC");

        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPaymentRow(rs));
                }
            }
        }
        return list;
    }

    private Booking lockBookingRow(Connection conn, int bookingId) throws Exception {
        String sql = "SELECT b.booking_id, b.booking_code, b.customer_id, b.room_type_id, b.room_quantity, b.guest_count, "
                   + "       b.booking_source, b.booking_date, b.check_in_date, b.check_out_date, b.special_requests, "
                   + "       b.estimated_total, b.required_deposit, b.paid_deposit, b.hold_expires_at, b.deposit_due_at, "
                   + "       b.status, b.cancel_reason, b.cancelled_at, b.handled_by, b.created_at, b.updated_at "
                   + "FROM bookings b WHERE b.booking_id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Booking b = new Booking();
                    b.setBookingId(rs.getInt("booking_id"));
                    b.setBookingCode(rs.getString("booking_code"));
                    b.setCustomerId(rs.getInt("customer_id"));
                    b.setRoomTypeId(rs.getInt("room_type_id"));
                    b.setRoomQuantity(rs.getInt("room_quantity"));
                    b.setGuestCount(rs.getInt("guest_count"));
                    b.setBookingSource(rs.getString("booking_source"));
                    b.setBookingDate(rs.getTimestamp("booking_date"));
                    b.setCheckInDate(rs.getDate("check_in_date"));
                    b.setCheckOutDate(rs.getDate("check_out_date"));
                    b.setSpecialRequests(rs.getString("special_requests"));
                    b.setEstimatedTotal(rs.getDouble("estimated_total"));
                    b.setRequiredDeposit(rs.getDouble("required_deposit"));
                    b.setPaidDeposit(rs.getDouble("paid_deposit"));
                    b.setHoldExpiresAt(rs.getTimestamp("hold_expires_at"));
                    b.setDepositDueAt(rs.getTimestamp("deposit_due_at"));
                    b.setStatus(rs.getString("status"));
                    b.setCancelReason(rs.getString("cancel_reason"));
                    b.setCancelledAt(rs.getTimestamp("cancelled_at"));
                    int hb = rs.getInt("handled_by");
                    b.setHandledBy(rs.wasNull() ? null : hb);
                    b.setCreatedAt(rs.getTimestamp("created_at"));
                    b.setUpdatedAt(rs.getTimestamp("updated_at"));
                    return b;
                }
            }
        }
        return null;
    }

    private Payment lockPaymentRow(Connection conn, int paymentId) throws Exception {
        String sql = "SELECT p.*, '' AS customer_name FROM payments p WHERE p.payment_id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, paymentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPaymentRow(rs);
                }
            }
        }
        return null;
    }

    private boolean hasPendingDepositPayment(Connection conn, int bookingId) throws Exception {
        String sql = "SELECT COUNT(*) FROM payments WHERE booking_id = ? AND transaction_type = ? AND status = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ps.setString(2, AppConstants.TX_DEPOSIT);
            ps.setString(3, AppConstants.TX_STATUS_PENDING);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private double sumActiveRefundsForBooking(Connection conn, int bookingId) throws Exception {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM payments WHERE booking_id = ? AND transaction_type = ? AND status IN (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ps.setString(2, AppConstants.TX_REFUND);
            ps.setString(3, AppConstants.TX_STATUS_PENDING);
            ps.setString(4, AppConstants.TX_STATUS_COMPLETED);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        }
    }

    private void cancelPendingDepositPayments(Connection conn, int bookingId, String reason) throws Exception {
        String sql = "UPDATE payments SET status = ?, notes = LEFT(CONCAT_WS(' | ', notes, ?), 255) "
                   + "WHERE booking_id = ? AND transaction_type = ? AND status = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, AppConstants.TX_STATUS_CANCELLED);
            ps.setString(2, reason);
            ps.setInt(3, bookingId);
            ps.setString(4, AppConstants.TX_DEPOSIT);
            ps.setString(5, AppConstants.TX_STATUS_PENDING);
            ps.executeUpdate();
        }
    }

    private String insertBookingPayment(Connection conn, int bookingId, int customerId, String txType,
                                        double amount, String method, String status, String referenceCode,
                                        String notes, Integer confirmedBy) throws Exception {
        String paymentCode = generateUniquePaymentCode(conn);
        String sql = "INSERT INTO payments (payment_code, booking_id, invoice_id, customer_id, transaction_type, "
                   + "amount, payment_method, status, reference_code, notes, confirmed_by) "
                   + "VALUES (?, ?, NULL, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paymentCode);
            ps.setInt(2, bookingId);
            ps.setInt(3, customerId);
            ps.setString(4, txType);
            ps.setDouble(5, amount);
            ps.setString(6, method);
            ps.setString(7, status);
            ps.setString(8, (referenceCode != null && !referenceCode.trim().isEmpty()) ? truncate(referenceCode.trim(), 50) : null);
            ps.setString(9, truncate(notes, 255));
            if (confirmedBy != null) {
                ps.setInt(10, confirmedBy);
            } else {
                ps.setNull(10, Types.INTEGER);
            }
            ps.executeUpdate();
        }
        return paymentCode;
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return null;
        return s.length() <= maxLen ? s : s.substring(0, maxLen);
    }

    private int countAvailableForType(Connection conn, int roomTypeId, Date checkIn, Date checkOut, Integer excludeBookingId) throws Exception {
        String sql = "SELECT "
                + "  (SELECT COUNT(*) FROM rooms r WHERE r.room_type_id = ? AND r.is_active = 1 AND r.status IN ('Available', 'Occupied')) AS usable_rooms, "
                + "  COALESCE((SELECT SUM(GREATEST(0, b.room_quantity - (SELECT COUNT(*) FROM stays s0 WHERE s0.booking_id = b.booking_id))) "
                + "            FROM bookings b "
                + "            WHERE b.room_type_id = ? "
                + "              AND ( "
                + "                   (b.status = 'Confirmed' AND (b.paid_deposit >= b.required_deposit OR b.deposit_due_at IS NULL OR b.deposit_due_at > NOW())) "
                + "                OR (b.status = 'Pending' AND (b.hold_expires_at IS NULL OR b.hold_expires_at > NOW())) "
                + "                OR b.status = 'CheckedIn' "
                + "              ) "
                + "              AND b.check_in_date < ? AND b.check_out_date > ? "
                + (excludeBookingId != null ? " AND b.booking_id <> ? " : "")
                + "  ), 0) AS booked_qty, "
                + "  (SELECT COUNT(*) FROM stays s JOIN rooms r2 ON s.room_id = r2.room_id "
                + "   WHERE r2.room_type_id = ? AND s.status = 'CheckedIn' "
                + "     AND DATE(s.actual_check_in) < ? "
                + "     AND GREATEST(s.expected_check_out, DATE_ADD(CURDATE(), INTERVAL 1 DAY)) > ?) AS stayed_qty";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            ps.setInt(idx++, roomTypeId);
            ps.setInt(idx++, roomTypeId);
            ps.setDate(idx++, checkOut);
            ps.setDate(idx++, checkIn);
            if (excludeBookingId != null) {
                ps.setInt(idx++, excludeBookingId);
            }
            ps.setInt(idx++, roomTypeId);
            ps.setDate(idx++, checkOut);
            ps.setDate(idx++, checkIn);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int usable = rs.getInt("usable_rooms");
                    int booked = rs.getInt("booked_qty");
                    int stayed = rs.getInt("stayed_qty");
                    return Math.max(0, usable - booked - stayed);
                }
            }
        }
        return 0;
    }

    private String findBookingCode(Connection conn, int bookingId) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("SELECT booking_code FROM bookings WHERE booking_id = ?")) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("booking_code");
                }
            }
        }
        return null;
    }

    private int getIntPolicy(Connection conn, String key, int fallback) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT policy_value FROM system_policies WHERE policy_key = ?")) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Integer.parseInt(rs.getString("policy_value").trim());
                }
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }

    private double getDoublePolicy(Connection conn, String key, double fallback) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT policy_value FROM system_policies WHERE policy_key = ?")) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Double.parseDouble(rs.getString("policy_value").trim());
                }
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }

    private String normalizePaymentMethod(String method, String fallback) {
        if (method != null && VALID_PAYMENT_METHODS.contains(method.trim())) {
            return method.trim();
        }
        return fallback;
    }

    private String formatVnd(double amount) {
        return NumberFormat.getInstance(new Locale("vi", "VN")).format(Math.round(amount)) + "₫";
    }

    private String generateUniqueCode(Connection conn) throws Exception {
        String prefix = "BK" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmm"));
        for (int i = 0; i < 10; i++) {
            int rand = ThreadLocalRandom.current().nextInt(100, 1000);
            String code = prefix + rand;
            try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM bookings WHERE booking_code = ?")) {
                ps.setString(1, code);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return code;
                    }
                }
            }
        }
        return "BK" + System.currentTimeMillis();
    }

    private String generateUniquePaymentCode(Connection conn) throws Exception {
        String prefix = "PM" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmm"));
        for (int i = 0; i < 10; i++) {
            int rand = ThreadLocalRandom.current().nextInt(100, 1000);
            String code = prefix + rand;
            try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM payments WHERE payment_code = ?")) {
                ps.setString(1, code);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return code;
                    }
                }
            }
        }
        return "PM" + System.currentTimeMillis();
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (Exception ignored) {
            }
        }
    }

    private String baseSelectSql() {
        return "SELECT b.booking_id, b.booking_code, b.customer_id, b.room_type_id, b.room_quantity, b.guest_count, "
               + "       b.booking_source, b.booking_date, b.check_in_date, b.check_out_date, b.special_requests, "
               + "       b.estimated_total, b.required_deposit, b.paid_deposit, b.hold_expires_at, b.deposit_due_at, "
               + "       b.status, b.cancel_reason, b.cancelled_at, b.handled_by, b.created_at, b.updated_at, "
               + "       c.full_name AS customer_name, c.phone AS customer_phone, rt.type_name AS room_type_name, "
               + "       (SELECT GROUP_CONCAT(r.room_number ORDER BY r.room_number SEPARATOR ', ') "
               + "        FROM stays s JOIN rooms r ON s.room_id = r.room_id WHERE s.booking_id = b.booking_id) AS assigned_rooms, "
               + "       (SELECT GROUP_CONCAT(i.invoice_code ORDER BY i.invoice_id SEPARATOR ', ') "
               + "        FROM invoices i WHERE i.booking_id = b.booking_id) AS inv_codes, "
               + "       COALESCE((SELECT SUM(i.total_amount) FROM invoices i WHERE i.booking_id = b.booking_id), 0) AS inv_total_amount, "
               + "       COALESCE((SELECT SUM(i.deposit_deducted) FROM invoices i WHERE i.booking_id = b.booking_id), 0) AS inv_deposit_deducted, "
               + "       COALESCE((SELECT SUM(i.final_payable) FROM invoices i WHERE i.booking_id = b.booking_id), 0) AS inv_final_payable, "
               + "       COALESCE((SELECT SUM(i.paid_amount) FROM invoices i WHERE i.booking_id = b.booking_id), 0) AS inv_paid_amount, "
               + "       (SELECT CASE "
               + "                 WHEN COUNT(*) = 0 THEN NULL "
               + "                 WHEN SUM(CASE WHEN i.payment_status = 'Paid' THEN 1 ELSE 0 END) = COUNT(*) THEN 'Paid' "
               + "                 WHEN SUM(CASE WHEN i.payment_status = 'Refunded' THEN 1 ELSE 0 END) = COUNT(*) THEN 'Refunded' "
               + "                 WHEN SUM(i.paid_amount) > 0 THEN 'PartiallyPaid' "
               + "                 ELSE 'Unpaid' "
               + "               END "
               + "        FROM invoices i WHERE i.booking_id = b.booking_id) AS inv_payment_status "
               + "FROM bookings b "
               + "JOIN customers c ON b.customer_id = c.customer_id "
               + "JOIN room_types rt ON b.room_type_id = rt.room_type_id";
    }

    private Booking mapRow(ResultSet rs) throws Exception {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("booking_id"));
        b.setBookingCode(rs.getString("booking_code"));
        b.setCustomerId(rs.getInt("customer_id"));
        b.setRoomTypeId(rs.getInt("room_type_id"));
        b.setRoomQuantity(rs.getInt("room_quantity"));
        b.setGuestCount(rs.getInt("guest_count"));
        b.setBookingSource(rs.getString("booking_source"));
        b.setBookingDate(rs.getTimestamp("booking_date"));
        b.setCheckInDate(rs.getDate("check_in_date"));
        b.setCheckOutDate(rs.getDate("check_out_date"));
        b.setSpecialRequests(rs.getString("special_requests"));
        b.setEstimatedTotal(rs.getDouble("estimated_total"));
        b.setRequiredDeposit(rs.getDouble("required_deposit"));
        b.setPaidDeposit(rs.getDouble("paid_deposit"));
        b.setHoldExpiresAt(rs.getTimestamp("hold_expires_at"));
        b.setDepositDueAt(rs.getTimestamp("deposit_due_at"));
        b.setStatus(rs.getString("status"));
        b.setCancelReason(rs.getString("cancel_reason"));
        b.setCancelledAt(rs.getTimestamp("cancelled_at"));
        int handledBy = rs.getInt("handled_by");
        b.setHandledBy(rs.wasNull() ? null : handledBy);
        b.setCreatedAt(rs.getTimestamp("created_at"));
        b.setUpdatedAt(rs.getTimestamp("updated_at"));
        b.setCustomerName(rs.getString("customer_name"));
        b.setCustomerPhone(rs.getString("customer_phone"));
        b.setRoomTypeName(rs.getString("room_type_name"));
        b.setAssignedRooms(rs.getString("assigned_rooms"));
        b.setInvoiceCode(rs.getString("inv_codes"));
        b.setInvoiceTotalAmount(rs.getDouble("inv_total_amount"));
        b.setInvoiceDepositDeducted(rs.getDouble("inv_deposit_deducted"));
        b.setInvoiceFinalPayable(rs.getDouble("inv_final_payable"));
        b.setInvoicePaidAmount(rs.getDouble("inv_paid_amount"));
        b.setInvoicePaymentStatus(rs.getString("inv_payment_status"));
        return b;
    }

    private Payment mapPaymentRow(ResultSet rs) throws Exception {
        Payment p = new Payment();
        p.setPaymentId(rs.getInt("payment_id"));
        p.setPaymentCode(rs.getString("payment_code"));
        int bookingId = rs.getInt("booking_id");
        p.setBookingId(rs.wasNull() ? null : bookingId);
        int invId = rs.getInt("invoice_id");
        p.setInvoiceId(rs.wasNull() ? null : invId);
        p.setCustomerId(rs.getInt("customer_id"));
        p.setTransactionType(rs.getString("transaction_type"));
        p.setAmount(rs.getDouble("amount"));
        p.setPaymentMethod(rs.getString("payment_method"));
        p.setPaymentTime(rs.getTimestamp("payment_time"));
        p.setStatus(rs.getString("status"));
        p.setReferenceCode(rs.getString("reference_code"));
        p.setNotes(rs.getString("notes"));
        int confirmedBy = rs.getInt("confirmed_by");
        p.setConfirmedBy(rs.wasNull() ? null : confirmedBy);
        p.setCustomerName(rs.getString("customer_name"));
        return p;
    }
}
