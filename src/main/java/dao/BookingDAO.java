package dao;

import model.Booking;
import utils.AppConstants;
import utils.DBUtils;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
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

    public int expirePendingHolds() throws Exception {
        try (Connection conn = DBUtils.getConnection()) {
            return expirePendingHolds(conn);
        }
    }

    public int expirePendingHolds(Connection conn) throws Exception {
        String sql = "UPDATE bookings SET status = ? " +
                     "WHERE status = ? AND hold_expires_at IS NOT NULL AND hold_expires_at <= NOW()";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, AppConstants.BOOKING_EXPIRED);
            ps.setString(2, AppConstants.BOOKING_PENDING);
            return ps.executeUpdate();
        }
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
            sb.append(" AND b.status = ? ");
            params.add(status.trim());
        }
        if (source != null && !source.trim().isEmpty()) {
            sb.append(" AND b.booking_source = ? ");
            params.add(source.trim());
        }
        if (checkInFrom != null) {
            sb.append(" AND b.check_in_date >= ? ");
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
                checkIn, checkOut, specialRequests, AppConstants.SOURCE_ONLINE, null);
    }

    public Booking createWalkInBooking(int customerId, int roomTypeId, int roomQuantity, int guestCount,
                                       Date checkIn, Date checkOut, String specialRequests, int handledByUserId) throws Exception {
        return createBookingInternal(customerId, roomTypeId, roomQuantity, guestCount,
                checkIn, checkOut, specialRequests, AppConstants.SOURCE_WALK_IN, handledByUserId);
    }

    private Booking createBookingInternal(int customerId, int roomTypeId, int roomQuantity, int guestCount,
                                          Date checkIn, Date checkOut, String specialRequests,
                                          String source, Integer handledByUserId) throws Exception {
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

            // Khoa hang room_type de chong dat trung khi 2 yeu cau gui dong thoi (Muc 3.6)
            double basePrice = 0;
            int standardCapacity = 0;
            boolean active = false;
            String lockSql = "SELECT base_price, standard_capacity, is_active FROM room_types WHERE room_type_id = ? FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                ps.setInt(1, roomTypeId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Không tìm thấy loại phòng đã chọn.");
                    }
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

            String insertSql = "INSERT INTO bookings (booking_code, customer_id, room_type_id, room_quantity, guest_count, " +
                    "booking_source, booking_date, check_in_date, check_out_date, special_requests, estimated_total, " +
                    "required_deposit, paid_deposit, hold_expires_at, deposit_due_at, status, handled_by) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0.00, ?, ?, ?, ?)";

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
                ps.setTimestamp(13, holdExpiresAt);
                ps.setTimestamp(14, depositDueAt);
                ps.setString(15, status);
                if (handledByUserId != null) {
                    ps.setInt(16, handledByUserId);
                } else {
                    ps.setNull(16, java.sql.Types.INTEGER);
                }
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        newId = keys.getInt(1);
                    }
                }
            }

            conn.commit();
            return findById(newId);
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    public void confirmBooking(int bookingId, int handledByUserId) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            Booking booking = null;
            String lockBookingSql = "SELECT booking_id, room_type_id, room_quantity, check_in_date, check_out_date, hold_expires_at, status " +
                                    "FROM bookings WHERE booking_id = ? FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(lockBookingSql)) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        booking = new Booking();
                        booking.setBookingId(rs.getInt("booking_id"));
                        booking.setRoomTypeId(rs.getInt("room_type_id"));
                        booking.setRoomQuantity(rs.getInt("room_quantity"));
                        booking.setCheckInDate(rs.getDate("check_in_date"));
                        booking.setCheckOutDate(rs.getDate("check_out_date"));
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

            Timestamp now = new Timestamp(System.currentTimeMillis());
            if (booking.getHoldExpiresAt() != null && !booking.getHoldExpiresAt().after(now)) {
                updateStatus(conn, bookingId, AppConstants.BOOKING_EXPIRED);
                conn.commit();
                throw new IllegalStateException("Đơn đặt phòng đã quá thời hạn giữ chỗ 15 phút và đã chuyển sang Expired.");
            }

            // Khoa hang room_type va kiem tra lai so luong phong kha dung (loai tru chinh don nay)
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

            String updSql = "UPDATE bookings SET status = ?, hold_expires_at = NULL, deposit_due_at = ?, handled_by = ? " +
                            "WHERE booking_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updSql)) {
                ps.setString(1, AppConstants.BOOKING_CONFIRMED);
                ps.setTimestamp(2, depositDueAt);
                ps.setInt(3, handledByUserId);
                ps.setInt(4, bookingId);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    public void rejectBooking(int bookingId, String reason, int handledByUserId) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            String status = null;
            try (PreparedStatement ps = conn.prepareStatement("SELECT status FROM bookings WHERE booking_id = ? FOR UPDATE")) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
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
                ps.setString(2, reason);
                ps.setInt(3, handledByUserId);
                ps.setInt(4, bookingId);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    public void cancelBooking(int bookingId, Integer requiredCustomerId, String reason, Integer handledByUserId) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            String status = null;
            int ownerCustomerId = 0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT customer_id, status FROM bookings WHERE booking_id = ? FOR UPDATE")) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        ownerCustomerId = rs.getInt("customer_id");
                        status = rs.getString("status");
                    }
                }
            }
            if (status == null) {
                throw new IllegalArgumentException("Không tìm thấy đơn đặt phòng.");
            }
            if (requiredCustomerId != null && ownerCustomerId != requiredCustomerId) {
                throw new SecurityException("Bạn không có quyền hủy đơn đặt phòng này.");
            }
            if (!AppConstants.BOOKING_PENDING.equals(status) && !AppConstants.BOOKING_CONFIRMED.equals(status)) {
                throw new IllegalStateException("Chỉ có thể hủy đơn ở trạng thái Pending hoặc Confirmed.");
            }

            String sql = "UPDATE bookings SET status = ?, cancel_reason = ?, cancelled_at = NOW(), hold_expires_at = NULL, " +
                         "handled_by = COALESCE(?, handled_by) WHERE booking_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, AppConstants.BOOKING_CANCELLED);
                ps.setString(2, reason);
                if (handledByUserId != null) {
                    ps.setInt(3, handledByUserId);
                } else {
                    ps.setNull(3, java.sql.Types.INTEGER);
                }
                ps.setInt(4, bookingId);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private int countAvailableForType(Connection conn, int roomTypeId, Date checkIn, Date checkOut, Integer excludeBookingId) throws Exception {
        String sql = "SELECT " +
                "  (SELECT COUNT(*) FROM rooms r WHERE r.room_type_id = ? AND r.is_active = 1 AND r.status IN ('Available', 'Occupied')) AS usable_rooms, " +
                "  COALESCE((SELECT SUM(b.room_quantity) FROM bookings b " +
                "            WHERE b.room_type_id = ? " +
                "              AND (b.status = 'Confirmed' OR (b.status = 'Pending' AND (b.hold_expires_at IS NULL OR b.hold_expires_at > NOW()))) " +
                "              AND b.check_in_date < ? AND b.check_out_date > ? " +
                (excludeBookingId != null ? " AND b.booking_id <> ? " : "") +
                "  ), 0) AS booked_qty, " +
                "  (SELECT COUNT(*) FROM stays s JOIN rooms r2 ON s.room_id = r2.room_id " +
                "   WHERE r2.room_type_id = ? AND s.status = 'CheckedIn' " +
                "     AND DATE(s.actual_check_in) < ? AND s.expected_check_out > ?) AS stayed_qty";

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

    private String baseSelectSql() {
        return "SELECT b.booking_id, b.booking_code, b.customer_id, b.room_type_id, b.room_quantity, b.guest_count, " +
               "       b.booking_source, b.booking_date, b.check_in_date, b.check_out_date, b.special_requests, " +
               "       b.estimated_total, b.required_deposit, b.paid_deposit, b.hold_expires_at, b.deposit_due_at, " +
               "       b.status, b.cancel_reason, b.cancelled_at, b.handled_by, b.created_at, b.updated_at, " +
               "       c.full_name AS customer_name, c.phone AS customer_phone, rt.type_name AS room_type_name, " +
               "       (SELECT GROUP_CONCAT(r.room_number ORDER BY r.room_number SEPARATOR ', ') " +
               "        FROM stays s JOIN rooms r ON s.room_id = r.room_id WHERE s.booking_id = b.booking_id) AS assigned_rooms " +
               "FROM bookings b " +
               "JOIN customers c ON b.customer_id = c.customer_id " +
               "JOIN room_types rt ON b.room_type_id = rt.room_type_id";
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
        return b;
    }
}
