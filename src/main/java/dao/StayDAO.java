package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import model.Booking;
import model.Room;
import model.Stay;
import utils.AppConstants;
import utils.DBUtils;

/**
 * DAO quan ly phieu thue / luu tru (bang stays) va luong Check-in / Check-out.
 */
public class StayDAO {

    private Stay mapRow(ResultSet rs) throws Exception {
        Stay s = new Stay();
        s.setStayId(rs.getInt("stay_id"));
        s.setStayCode(rs.getString("stay_code"));
        int bookingId = rs.getInt("booking_id");
        s.setBookingId(rs.wasNull() ? null : bookingId);
        s.setCustomerId(rs.getInt("customer_id"));
        s.setRoomId(rs.getInt("room_id"));
        s.setActualCheckIn(rs.getTimestamp("actual_check_in"));
        s.setExpectedCheckOut(rs.getDate("expected_check_out"));
        s.setActualCheckOut(rs.getTimestamp("actual_check_out"));
        s.setNightlyRate(rs.getDouble("nightly_rate"));
        s.setStatus(rs.getString("status"));
        int checkedInBy = rs.getInt("checked_in_by");
        s.setCheckedInBy(rs.wasNull() ? null : checkedInBy);
        int checkedOutBy = rs.getInt("checked_out_by");
        s.setCheckedOutBy(rs.wasNull() ? null : checkedOutBy);
        s.setNotes(rs.getString("notes"));
        s.setCustomerName(rs.getString("customer_name"));
        s.setRoomNumber(rs.getString("room_number"));
        s.setRoomTypeName(rs.getString("room_type_name"));
        s.setPaidDeposit(rs.getDouble("paid_deposit"));
        s.setRequiredDeposit(rs.getDouble("required_deposit"));
        s.setBookingEstimatedTotal(rs.getDouble("estimated_total"));
        return s;
    }

    public List<Stay> search(String keyword, String status) throws Exception {
        return search(keyword, status, null, null, null);
    }

    public List<Stay> search(String keyword, String status, String paymentStatus, Date dateFrom, Date dateTo) throws Exception {
        List<Stay> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT s.*, c.full_name AS customer_name, r.room_number, rt.type_name AS room_type_name, "
                + "COALESCE(b.paid_deposit, 0) AS paid_deposit, "
                + "COALESCE(b.required_deposit, 0) AS required_deposit, "
                + "COALESCE(b.estimated_total, 0) AS estimated_total "
                + "FROM stays s "
                + "JOIN customers c ON s.customer_id = c.customer_id "
                + "JOIN rooms r ON s.room_id = r.room_id "
                + "JOIN room_types rt ON r.room_type_id = rt.room_type_id "
                + "LEFT JOIN bookings b ON s.booking_id = b.booking_id "
                + "LEFT JOIN invoices i ON i.stay_id = s.stay_id "
                + "WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (s.stay_code LIKE ? OR c.full_name LIKE ? OR r.room_number LIKE ? "
                    + "OR COALESCE(i.invoice_code, '') LIKE ? "
                    + "OR EXISTS (SELECT 1 FROM payments p WHERE p.invoice_id = i.invoice_id AND (p.payment_code LIKE ? OR COALESCE(p.reference_code, '') LIKE ?)))");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (status != null && !status.trim().isEmpty() && !"all".equalsIgnoreCase(status)) {
            sql.append(" AND s.status = ?");
            params.add(status.trim());
        }
        if (paymentStatus != null && !paymentStatus.trim().isEmpty() && !"all".equalsIgnoreCase(paymentStatus)) {
            sql.append(" AND i.payment_status = ?");
            params.add(paymentStatus.trim());
        }
        if (dateFrom != null) {
            sql.append(" AND (DATE(s.actual_check_in) >= ? OR (i.issued_at IS NOT NULL AND DATE(i.issued_at) >= ?) "
                    + "OR EXISTS (SELECT 1 FROM payments p WHERE p.invoice_id = i.invoice_id AND DATE(p.payment_time) >= ?))");
            params.add(dateFrom);
            params.add(dateFrom);
            params.add(dateFrom);
        }
        if (dateTo != null) {
            sql.append(" AND (DATE(s.actual_check_in) <= ? OR (i.issued_at IS NOT NULL AND DATE(i.issued_at) <= ?) "
                    + "OR EXISTS (SELECT 1 FROM payments p WHERE p.invoice_id = i.invoice_id AND DATE(p.payment_time) <= ?))");
            params.add(dateTo);
            params.add(dateTo);
            params.add(dateTo);
        }
        sql.append(" ORDER BY s.stay_id DESC");

        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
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

    public List<Stay> findByRoomId(int roomId) throws Exception {
        List<Stay> list = new ArrayList<>();
        String sql = "SELECT s.*, c.full_name AS customer_name, r.room_number, rt.type_name AS room_type_name, "
                + "COALESCE(b.paid_deposit, 0) AS paid_deposit, "
                + "COALESCE(b.required_deposit, 0) AS required_deposit, "
                + "COALESCE(b.estimated_total, 0) AS estimated_total "
                + "FROM stays s "
                + "JOIN customers c ON s.customer_id = c.customer_id "
                + "JOIN rooms r ON s.room_id = r.room_id "
                + "JOIN room_types rt ON r.room_type_id = rt.room_type_id "
                + "LEFT JOIN bookings b ON s.booking_id = b.booking_id "
                + "WHERE s.room_id = ? "
                + "ORDER BY s.stay_id DESC LIMIT 15";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Stay findById(int stayId) throws Exception {
        try (Connection conn = DBUtils.getConnection()) {
            return findById(conn, stayId);
        }
    }

    public Stay findById(Connection conn, int stayId) throws Exception {
        String sql = "SELECT s.*, c.full_name AS customer_name, r.room_number, rt.type_name AS room_type_name, "
                + "COALESCE(b.paid_deposit, 0) AS paid_deposit, "
                + "COALESCE(b.required_deposit, 0) AS required_deposit, "
                + "COALESCE(b.estimated_total, 0) AS estimated_total "
                + "FROM stays s "
                + "JOIN customers c ON s.customer_id = c.customer_id "
                + "JOIN rooms r ON s.room_id = r.room_id "
                + "JOIN room_types rt ON r.room_type_id = rt.room_type_id "
                + "LEFT JOIN bookings b ON s.booking_id = b.booking_id "
                + "WHERE s.stay_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stayId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Lay danh sach booking da xac nhan (Confirmed) hoac con phong chua nhan cho nhan phong.
     */
    public List<Booking> findConfirmedBookings() throws Exception {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.booking_id, b.booking_code, b.customer_id, b.room_type_id, b.check_in_date, "
                + "b.check_out_date, b.room_quantity, b.estimated_total, b.status, "
                + "c.full_name AS customer_name, rt.type_name AS room_type_name "
                + "FROM bookings b "
                + "JOIN customers c ON b.customer_id = c.customer_id "
                + "JOIN room_types rt ON b.room_type_id = rt.room_type_id "
                + "WHERE (b.status = ? "
                + "   OR (b.status = ? AND (SELECT COUNT(*) FROM stays s WHERE s.booking_id = b.booking_id) < b.room_quantity)) "
                + "ORDER BY b.check_in_date ASC, b.booking_id DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, AppConstants.BOOKING_CONFIRMED);
            ps.setString(2, AppConstants.BOOKING_CHECKED_IN);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Booking b = new Booking();
                    b.setBookingId(rs.getInt("booking_id"));
                    b.setBookingCode(rs.getString("booking_code"));
                    b.setCustomerId(rs.getInt("customer_id"));
                    b.setRoomTypeId(rs.getInt("room_type_id"));
                    b.setCheckInDate(rs.getDate("check_in_date"));
                    b.setCheckOutDate(rs.getDate("check_out_date"));
                    b.setRoomQuantity(rs.getInt("room_quantity"));
                    b.setEstimatedTotal(rs.getDouble("estimated_total"));
                    b.setStatus(rs.getString("status"));
                    b.setCustomerName(rs.getString("customer_name"));
                    b.setRoomTypeName(rs.getString("room_type_name"));
                    list.add(b);
                }
            }
        }
        return list;
    }

    /**
     * Lay danh sach phong dang khai thac (is_active = 1) va Available de phan phong khi check-in / nang cap.
     */
    public List<Room> findAvailableRooms() throws Exception {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT r.room_id, r.room_number, r.room_type_id, r.floor, r.status, r.price_per_night, "
                + "rt.type_name AS room_type_name "
                + "FROM rooms r "
                + "JOIN room_types rt ON r.room_type_id = rt.room_type_id "
                + "WHERE r.is_active = 1 AND r.status = ? "
                + "  AND NOT EXISTS (SELECT 1 FROM stays s WHERE s.room_id = r.room_id AND s.status = ?) "
                + "ORDER BY r.room_number ASC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, AppConstants.ROOM_AVAILABLE);
            ps.setString(2, AppConstants.STAY_CHECKED_IN);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Room r = new Room();
                    r.setRoomId(rs.getInt("room_id"));
                    r.setRoomNumber(rs.getString("room_number"));
                    r.setRoomTypeId(rs.getInt("room_type_id"));
                    r.setFloor(rs.getInt("floor"));
                    r.setStatus(rs.getString("status"));
                    r.setPricePerNight(rs.getDouble("price_per_night"));
                    r.setRoomTypeName(rs.getString("room_type_name"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    /**
     * Lay don gia thuc te cua phong (rooms.price_per_night) theo room_id de tu dong dien khi chon phong.
     */
    public Map<Integer, Double> findAvailableRoomPrices() throws Exception {
        Map<Integer, Double> map = new HashMap<>();
        String sql = "SELECT r.room_id, r.price_per_night "
                + "FROM rooms r "
                + "WHERE r.is_active = 1 AND r.status = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, AppConstants.ROOM_AVAILABLE);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getInt("room_id"), rs.getDouble("price_per_night"));
                }
            }
        }
        return map;
    }

    /**
     * Nhan phong (Check-in):
     * - Kiem tra ngay du kien tra > hom nay, gia >= 0
     * - Kiem tra phong is_active = 1, Available va khong trung phieu thue CheckedIn
     * - Neu co bookingId: kiem tra khop customer_id, khop room_type_id, trang thai Confirmed/CheckedIn va chua vuot room_quantity
     * - Tao phieu thue CheckedIn, chuyen phong -> Occupied, booking -> CheckedIn trong cung transaction.
     */
    public int checkIn(Integer bookingId, int customerId, int roomId, Date expectedCheckOut,
                       double nightlyRate, Integer staffUserId, String notes) throws Exception {
        if (nightlyRate < 0) {
            throw new IllegalArgumentException("Giá phòng mỗi đêm không được âm.");
        }
        if (expectedCheckOut == null || !expectedCheckOut.toLocalDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày dự kiến trả phòng phải sau ngày nhận phòng (hôm nay).");
        }

        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            // Kiem tra ton tai khach hang
            try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM customers WHERE customer_id = ?")) {
                ps.setInt(1, customerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Không tìm thấy hồ sơ khách hàng #" + customerId + ".");
                    }
                }
            }

            // Khoa va kiem tra phong thuc te (is_active = 1 & Available)
            int roomTypeId;
            boolean roomActive;
            String roomStatus;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT room_type_id, status, is_active FROM rooms WHERE room_id = ? FOR UPDATE")) {
                ps.setInt(1, roomId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Không tìm thấy phòng được chọn.");
                    }
                    roomTypeId = rs.getInt("room_type_id");
                    roomStatus = rs.getString("status");
                    roomActive = rs.getBoolean("is_active");
                }
            }
            if (!roomActive) {
                throw new IllegalStateException("Phòng được chọn hiện đã ngừng khai thác.");
            }
            if (!AppConstants.ROOM_AVAILABLE.equals(roomStatus)) {
                throw new IllegalStateException("Phòng được chọn hiện không ở trạng thái Available (" + roomStatus + ").");
            }

            // Chong trung luu tru tren cung 1 phong vat ly
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT 1 FROM stays WHERE room_id = ? AND status = ? LIMIT 1")) {
                ps.setInt(1, roomId);
                ps.setString(2, AppConstants.STAY_CHECKED_IN);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalStateException("Phòng này đang có lượt lưu trú chưa trả phòng.");
                    }
                }
            }

            if (bookingId != null) {
                int roomQty = 1;
                int bookingCustomerId;
                int bookingRoomTypeId;
                String bStatus;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT customer_id, room_type_id, room_quantity, status FROM bookings WHERE booking_id = ? FOR UPDATE")) {
                    ps.setInt(1, bookingId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Không tìm thấy đơn đặt phòng.");
                        }
                        bookingCustomerId = rs.getInt("customer_id");
                        bookingRoomTypeId = rs.getInt("room_type_id");
                        roomQty = Math.max(1, rs.getInt("room_quantity"));
                        bStatus = rs.getString("status");
                    }
                }
                if (bookingCustomerId != customerId) {
                    throw new IllegalArgumentException("Mã khách hàng không khớp với đơn đặt phòng đã chọn.");
                }
                if (bookingRoomTypeId != roomTypeId) {
                    throw new IllegalArgumentException("Phòng được phân công không đúng hạng phòng của đơn đặt phòng.");
                }
                if (!AppConstants.BOOKING_CONFIRMED.equals(bStatus) && !AppConstants.BOOKING_CHECKED_IN.equals(bStatus)) {
                    throw new IllegalStateException("Chỉ được nhận phòng từ đơn đặt phòng đã xác nhận (Confirmed). Trạng thái hiện tại: " + bStatus);
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT COUNT(*) FROM stays WHERE booking_id = ?")) {
                    ps.setInt(1, bookingId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) >= roomQty) {
                            throw new IllegalStateException("Đơn đặt phòng này đã nhận đủ số lượng phòng (" + roomQty + " phòng).");
                        }
                    }
                }
            }

            String stayCode = generateUniqueStayCode(conn);
            String insertStay = "INSERT INTO stays (stay_code, booking_id, customer_id, room_id, "
                    + "expected_check_out, nightly_rate, status, checked_in_by, notes) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            int stayId;
            try (PreparedStatement ps = conn.prepareStatement(insertStay, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, stayCode);
                if (bookingId != null) {
                    ps.setInt(2, bookingId);
                } else {
                    ps.setNull(2, Types.INTEGER);
                }
                ps.setInt(3, customerId);
                ps.setInt(4, roomId);
                ps.setDate(5, expectedCheckOut);
                ps.setDouble(6, nightlyRate);
                ps.setString(7, AppConstants.STAY_CHECKED_IN);
                if (staffUserId != null) {
                    ps.setInt(8, staffUserId);
                } else {
                    ps.setNull(8, Types.INTEGER);
                }
                ps.setString(9, notes);
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new Exception("Không lấy được stay_id sau khi tạo phiếu thuê.");
                    }
                    stayId = keys.getInt(1);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE rooms SET status = ? WHERE room_id = ?")) {
                ps.setString(1, AppConstants.ROOM_OCCUPIED);
                ps.setInt(2, roomId);
                ps.executeUpdate();
            }

            if (bookingId != null) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE bookings SET status = ? WHERE booking_id = ?")) {
                    ps.setString(1, AppConstants.BOOKING_CHECKED_IN);
                    ps.setInt(2, bookingId);
                    ps.executeUpdate();
                }
            }

            conn.commit();
            return stayId;
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Tra phong + lap hoa don + tao cong viec ve sinh trong CUNG 1 transaction.
     */
    public int checkOutAndCreateInvoice(int stayId, double surcharge, int pointsToRedeem,
                                        Integer staffUserId, String notes) throws Exception {
        if (surcharge < 0) {
            throw new IllegalArgumentException("Phụ phí không được âm.");
        }
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            checkOut(conn, stayId, staffUserId);
            Stay updatedStay = findById(conn, stayId);
            if (updatedStay == null) {
                throw new Exception("Không tìm thấy phiếu thuê sau khi trả phòng.");
            }
            int invoiceId = new InvoiceDAO().createForStay(conn, updatedStay, surcharge, pointsToRedeem, staffUserId, notes);

            conn.commit();
            return invoiceId;
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public boolean checkOut(int stayId, Integer staffUserId) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);
            boolean ok = checkOut(conn, stayId, staffUserId);
            conn.commit();
            return ok;
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Tra phong (Check-out): khoa phieu thue, kiem tra ngay tra >= ngay nhan,
     * cap nhat CheckedOut, phong -> Cleaning, tao task Cleaning trong room_maintenance_logs,
     * va cap nhat booking -> Completed (khi tat ca phong da tra).
     */
    public boolean checkOut(Connection conn, int stayId, Integer staffUserId) throws Exception {
        int roomId;
        Integer bookingId;
        Timestamp actualCheckIn;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT room_id, booking_id, status, actual_check_in FROM stays WHERE stay_id = ? FOR UPDATE")) {
            ps.setInt(1, stayId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Không tìm thấy phiếu thuê.");
                }
                if (!AppConstants.STAY_CHECKED_IN.equals(rs.getString("status"))) {
                    throw new IllegalStateException("Phiếu thuê không ở trạng thái CheckedIn.");
                }
                roomId = rs.getInt("room_id");
                int bId = rs.getInt("booking_id");
                bookingId = rs.wasNull() ? null : bId;
                actualCheckIn = rs.getTimestamp("actual_check_in");
            }
        }

        if (actualCheckIn != null) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT CASE WHEN NOW() < ? THEN 1 ELSE 0 END")) {
                ps.setTimestamp(1, actualCheckIn);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 1) {
                        throw new IllegalStateException("Thời điểm trả phòng thực tế không thể trước thời điểm nhận phòng.");
                    }
                }
            }
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE stays SET status = ?, actual_check_out = NOW(), checked_out_by = ? WHERE stay_id = ?")) {
            ps.setString(1, AppConstants.STAY_CHECKED_OUT);
            if (staffUserId != null) {
                ps.setInt(2, staffUserId);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setInt(3, stayId);
            ps.executeUpdate();
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE rooms SET status = ? WHERE room_id = ?")) {
            ps.setString(1, AppConstants.ROOM_CLEANING);
            ps.setInt(2, roomId);
            ps.executeUpdate();
        }

        // Tu dong tao phieu ve sinh Pending cho phong vua tra (Muc 3.8 - A2)
        String logSql = "INSERT INTO room_maintenance_logs (room_id, stay_id, task_type, issue_description, status, reported_by, notes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(logSql)) {
            ps.setInt(1, roomId);
            ps.setInt(2, stayId);
            ps.setString(3, AppConstants.TASK_CLEANING);
            ps.setString(4, "Dọn dẹp phòng sau khi khách trả phòng");
            ps.setString(5, AppConstants.TASK_STATUS_PENDING);
            if (staffUserId != null) {
                ps.setInt(6, staffUserId);
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.setString(7, "Tự động tạo khi trả phòng");
            ps.executeUpdate();
        }

        if (bookingId != null) {
            int roomQty = 1;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT room_quantity FROM bookings WHERE booking_id = ? FOR UPDATE")) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        roomQty = Math.max(1, rs.getInt("room_quantity"));
                    }
                }
            }
            int activeStays = 0;
            int totalStays = 0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) AS total_cnt, "
                    + "SUM(CASE WHEN status = ? THEN 1 ELSE 0 END) AS active_cnt "
                    + "FROM stays WHERE booking_id = ?")) {
                ps.setString(1, AppConstants.STAY_CHECKED_IN);
                ps.setInt(2, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totalStays = rs.getInt("total_cnt");
                        activeStays = rs.getInt("active_cnt");
                    }
                }
            }

            String nextBookingStatus = null;
            if (activeStays == 0 && totalStays >= roomQty) {
                nextBookingStatus = AppConstants.BOOKING_COMPLETED;
            } else if (activeStays == 0 && totalStays < roomQty) {
                nextBookingStatus = AppConstants.BOOKING_CONFIRMED;
            }

            if (nextBookingStatus != null) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE bookings SET status = ? WHERE booking_id = ?")) {
                    ps.setString(1, nextBookingStatus);
                    ps.setInt(2, bookingId);
                    ps.executeUpdate();
                }
            }
        }

        return true;
    }

    private String generateUniqueStayCode(Connection conn) throws Exception {
        for (int i = 0; i < 10; i++) {
            long suffix = (System.currentTimeMillis() % 1000000L) * 100 + ThreadLocalRandom.current().nextInt(100);
            String code = String.format("ST%08d", suffix % 100000000L);
            try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM stays WHERE stay_code = ?")) {
                ps.setString(1, code);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return code;
                    }
                }
            }
        }
        return "ST" + (System.nanoTime() % 1000000000L);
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
}
