package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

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
        return s;
    }

    public List<Stay> search(String keyword, String status) throws Exception {
        List<Stay> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT s.*, c.full_name AS customer_name, r.room_number, rt.type_name AS room_type_name "
                + "FROM stays s "
                + "JOIN customers c ON s.customer_id = c.customer_id "
                + "JOIN rooms r ON s.room_id = r.room_id "
                + "JOIN room_types rt ON r.room_type_id = rt.room_type_id "
                + "WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (s.stay_code LIKE ? OR c.full_name LIKE ? OR r.room_number LIKE ?)");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (status != null && !status.trim().isEmpty() && !"all".equalsIgnoreCase(status)) {
            sql.append(" AND s.status = ?");
            params.add(status.trim());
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

    public Stay findById(int stayId) throws Exception {
        String sql = "SELECT s.*, c.full_name AS customer_name, r.room_number, rt.type_name AS room_type_name "
                + "FROM stays s "
                + "JOIN customers c ON s.customer_id = c.customer_id "
                + "JOIN rooms r ON s.room_id = r.room_id "
                + "JOIN room_types rt ON r.room_type_id = rt.room_type_id "
                + "WHERE s.stay_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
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
     * Lay danh sach booking da xac nhan (Confirmed) cho nhan phong.
     */
    public List<Booking> findConfirmedBookings() throws Exception {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.booking_id, b.booking_code, b.customer_id, b.room_type_id, b.check_in_date, "
                + "b.check_out_date, b.room_quantity, b.estimated_total, b.status, "
                + "c.full_name AS customer_name, rt.type_name AS room_type_name "
                + "FROM bookings b "
                + "JOIN customers c ON b.customer_id = c.customer_id "
                + "JOIN room_types rt ON b.room_type_id = rt.room_type_id "
                + "WHERE b.status = ? "
                + "ORDER BY b.check_in_date ASC, b.booking_id DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, AppConstants.BOOKING_CONFIRMED);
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
     * Lay danh sach phong dang Available de phan phong khi check-in.
     */
    public List<Room> findAvailableRooms() throws Exception {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT r.room_id, r.room_number, r.room_type_id, r.floor, r.status, "
                + "rt.type_name AS room_type_name, rt.base_price "
                + "FROM rooms r "
                + "JOIN room_types rt ON r.room_type_id = rt.room_type_id "
                + "WHERE r.status = ? "
                + "ORDER BY r.room_number ASC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, AppConstants.ROOM_AVAILABLE);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Room r = new Room();
                    r.setRoomId(rs.getInt("room_id"));
                    r.setRoomNumber(rs.getString("room_number"));
                    r.setRoomTypeId(rs.getInt("room_type_id"));
                    r.setFloor(rs.getInt("floor"));
                    r.setStatus(rs.getString("status"));
                    r.setRoomTypeName(rs.getString("room_type_name"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    /**
     * Lay bang gia niem yet (base_price) theo room_id de tu dong dien khi chon phong.
     */
    public java.util.Map<Integer, Double> findAvailableRoomPrices() throws Exception {
        java.util.Map<Integer, Double> map = new java.util.HashMap<>();
        String sql = "SELECT r.room_id, rt.base_price "
                + "FROM rooms r "
                + "JOIN room_types rt ON r.room_type_id = rt.room_type_id "
                + "WHERE r.status = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, AppConstants.ROOM_AVAILABLE);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getInt("room_id"), rs.getDouble("base_price"));
                }
            }
        }
        return map;
    }

    /**
     * Nhan phong (Check-in): tao phieu thue CheckedIn, chuyen phong -> Occupied,
     * va chuyen booking (neu co) -> CheckedIn trong cung transaction.
     */
    public int checkIn(Integer bookingId, int customerId, int roomId, Date expectedCheckOut,
                       double nightlyRate, Integer staffUserId, String notes) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            String stayCode = "ST" + System.currentTimeMillis() % 100000000L;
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

            // Cap nhat trang thai phong -> Occupied
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE rooms SET status = ? WHERE room_id = ? AND status = ?")) {
                ps.setString(1, AppConstants.ROOM_OCCUPIED);
                ps.setInt(2, roomId);
                ps.setString(3, AppConstants.ROOM_AVAILABLE);
                int updated = ps.executeUpdate();
                if (updated == 0) {
                    throw new Exception("Phòng được chọn hiện không ở trạng thái Available.");
                }
            }

            // Cap nhat trang thai booking -> CheckedIn (neu check-in tu booking)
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
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignored) {}
            }
        }
    }

    /**
     * Tra phong (Check-out): cap nhat phieu thue CheckedOut, phong -> Cleaning,
     * booking (neu co) -> Completed.
     */
    public boolean checkOut(int stayId, Integer staffUserId) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            int roomId = -1;
            Integer bookingId = null;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT room_id, booking_id, status FROM stays WHERE stay_id = ?")) {
                ps.setInt(1, stayId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new Exception("Không tìm thấy phiếu thuê.");
                    }
                    if (!AppConstants.STAY_CHECKED_IN.equals(rs.getString("status"))) {
                        throw new Exception("Phiếu thuê không ở trạng thái CheckedIn.");
                    }
                    roomId = rs.getInt("room_id");
                    int bId = rs.getInt("booking_id");
                    bookingId = rs.wasNull() ? null : bId;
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

            if (bookingId != null) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE bookings SET status = ? WHERE booking_id = ?")) {
                    ps.setString(1, AppConstants.BOOKING_COMPLETED);
                    ps.setInt(2, bookingId);
                    ps.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignored) {}
            }
        }
    }
}
