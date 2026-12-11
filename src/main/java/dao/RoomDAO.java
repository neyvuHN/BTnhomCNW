package dao;

import model.Room;
import utils.AppConstants;
import utils.DBUtils;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RoomDAO {

    private static final Set<String> VALID_ROOM_STATUSES = new HashSet<>(Arrays.asList(
            AppConstants.ROOM_AVAILABLE,
            AppConstants.ROOM_OCCUPIED,
            AppConstants.ROOM_CLEANING,
            AppConstants.ROOM_MAINTENANCE
    ));

    /**
     * Diem giao tiep chuan giua Nguoi A va Nguoi B (Muc 3.4, 3.7, 3.8).
     */
    public boolean updateStatus(int roomId, String status) throws Exception {
        try (Connection conn = DBUtils.getConnection()) {
            return updateStatus(conn, roomId, status);
        }
    }

    public boolean updateStatus(Connection conn, int roomId, String status) throws Exception {
        if (!VALID_ROOM_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Trang thai phong khong hop le: " + status);
        }
        String sql = "UPDATE rooms SET status = ? WHERE room_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, roomId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Room> findAll() throws Exception {
        return search(null, null, null, null);
    }

    public List<Room> search(String keyword, Integer roomTypeId, String status, Boolean activeOnly) throws Exception {
        return search(keyword, roomTypeId, status, activeOnly, null, null, null);
    }

    public List<Room> search(String keyword, Integer roomTypeId, String status, Boolean activeOnly,
                             Integer minCapacity, Date availCheckIn, Date availCheckOut) throws Exception {
        List<Room> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder(
                "SELECT r.room_id, r.room_number, r.room_type_id, r.floor, r.capacity, " +
                "       r.price_per_night, r.status, r.description, r.is_active, " +
                "       rt.type_name, rt.type_code " +
                "FROM rooms r " +
                "JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = "%" + keyword.trim() + "%";
            sb.append(" AND (CAST(r.room_id AS CHAR) LIKE ? OR r.room_number LIKE ? OR r.description LIKE ? OR rt.type_name LIKE ? OR rt.type_code LIKE ?) ");
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (roomTypeId != null) {
            sb.append(" AND r.room_type_id = ? ");
            params.add(roomTypeId);
        }
        if (status != null && !status.trim().isEmpty()) {
            sb.append(" AND r.status = ? ");
            params.add(status.trim());
        }
        if (activeOnly != null) {
            sb.append(" AND r.is_active = ? ");
            params.add(activeOnly ? 1 : 0);
        }
        if (minCapacity != null && minCapacity > 0) {
            sb.append(" AND r.capacity >= ? ");
            params.add(minCapacity);
        }
        if (availCheckIn != null && availCheckOut != null && availCheckOut.toLocalDate().isAfter(availCheckIn.toLocalDate())) {
            sb.append(" AND r.is_active = 1 AND r.status IN ('Available', 'Occupied') ");
            sb.append(" AND NOT EXISTS (SELECT 1 FROM stays s WHERE s.room_id = r.room_id AND s.status = 'CheckedIn' "
                    + "AND DATE(s.actual_check_in) < ? AND GREATEST(s.expected_check_out, DATE_ADD(CURDATE(), INTERVAL 1 DAY)) > ?) ");
            params.add(availCheckOut);
            params.add(availCheckIn);
            sb.append(" AND ( "
                    + "   (SELECT COUNT(*) FROM rooms r2 WHERE r2.room_type_id = r.room_type_id AND r2.is_active = 1 AND r2.status IN ('Available', 'Occupied')) "
                    + " - COALESCE((SELECT SUM(GREATEST(0, b.room_quantity - (SELECT COUNT(*) FROM stays s0 WHERE s0.booking_id = b.booking_id))) "
                    + "             FROM bookings b WHERE b.room_type_id = r.room_type_id "
                    + "               AND ((b.status = 'Confirmed' AND (b.paid_deposit >= b.required_deposit OR b.deposit_due_at IS NULL OR b.deposit_due_at > NOW())) "
                    + "                    OR (b.status = 'Pending' AND (b.hold_expires_at IS NULL OR b.hold_expires_at > NOW())) "
                    + "                    OR b.status = 'CheckedIn') "
                    + "               AND b.check_in_date < ? AND b.check_out_date > ?), 0) "
                    + " - (SELECT COUNT(*) FROM stays s3 JOIN rooms r3 ON s3.room_id = r3.room_id "
                    + "    WHERE r3.room_type_id = r.room_type_id AND s3.status = 'CheckedIn' "
                    + "      AND DATE(s3.actual_check_in) < ? AND GREATEST(s3.expected_check_out, DATE_ADD(CURDATE(), INTERVAL 1 DAY)) > ?) "
                    + ") >= 1 ");
            params.add(availCheckOut);
            params.add(availCheckIn);
            params.add(availCheckOut);
            params.add(availCheckIn);
        }
        sb.append(" ORDER BY r.floor ASC, r.room_number ASC");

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

    public List<Room> findAvailableByRoomType(int roomTypeId) throws Exception {
        return search(null, roomTypeId, AppConstants.ROOM_AVAILABLE, Boolean.TRUE);
    }

    public Room findById(int roomId) throws Exception {
        String sql = "SELECT r.room_id, r.room_number, r.room_type_id, r.floor, r.capacity, " +
                     "       r.price_per_night, r.status, r.description, r.is_active, " +
                     "       rt.type_name, rt.type_code " +
                     "FROM rooms r " +
                     "JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                     "WHERE r.room_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByRoomNumber(String roomNumber, Integer excludeRoomId) throws Exception {
        String sql = excludeRoomId == null
                ? "SELECT COUNT(*) FROM rooms WHERE room_number = ?"
                : "SELECT COUNT(*) FROM rooms WHERE room_number = ? AND room_id <> ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roomNumber);
            if (excludeRoomId != null) {
                ps.setInt(2, excludeRoomId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int insert(Room room) throws Exception {
        String sql = "INSERT INTO rooms (room_number, room_type_id, floor, capacity, price_per_night, status, description, is_active) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, room.getRoomNumber());
            ps.setInt(2, room.getRoomTypeId());
            ps.setInt(3, room.getFloor());
            ps.setInt(4, room.getCapacity());
            ps.setDouble(5, room.getPricePerNight());
            ps.setString(6, room.getStatus() != null ? room.getStatus() : AppConstants.ROOM_AVAILABLE);
            ps.setString(7, room.getDescription());
            ps.setBoolean(8, room.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean update(Room room) throws Exception {
        String sql = "UPDATE rooms SET room_number = ?, room_type_id = ?, floor = ?, capacity = ?, " +
                     "price_per_night = ?, status = ?, description = ?, is_active = ? WHERE room_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, room.getRoomNumber());
            ps.setInt(2, room.getRoomTypeId());
            ps.setInt(3, room.getFloor());
            ps.setInt(4, room.getCapacity());
            ps.setDouble(5, room.getPricePerNight());
            ps.setString(6, room.getStatus());
            ps.setString(7, room.getDescription());
            ps.setBoolean(8, room.isActive());
            ps.setInt(9, room.getRoomId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean toggleActive(int roomId, boolean active) throws Exception {
        String sql = "UPDATE rooms SET is_active = ? WHERE room_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, roomId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isReferenced(int roomId) throws Exception {
        String sql = "SELECT (" +
                     "  (SELECT COUNT(*) FROM stays WHERE room_id = ?) + " +
                     "  (SELECT COUNT(*) FROM room_upgrades WHERE old_room_id = ? OR new_room_id = ?) + " +
                     "  (SELECT COUNT(*) FROM room_maintenance_logs WHERE room_id = ?)" +
                     ") AS ref_count";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setInt(2, roomId);
            ps.setInt(3, roomId);
            ps.setInt(4, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt("ref_count") > 0;
            }
        }
    }

    public boolean deleteIfUnused(int roomId) throws Exception {
        if (isReferenced(roomId)) {
            return false;
        }
        String sql = "DELETE FROM rooms WHERE room_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countByStatus(String status) throws Exception {
        String sql = "SELECT COUNT(*) FROM rooms WHERE is_active = 1 AND status = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Room mapRow(ResultSet rs) throws Exception {
        Room r = new Room();
        r.setRoomId(rs.getInt("room_id"));
        r.setRoomNumber(rs.getString("room_number"));
        r.setRoomTypeId(rs.getInt("room_type_id"));
        r.setFloor(rs.getInt("floor"));
        r.setCapacity(rs.getInt("capacity"));
        r.setPricePerNight(rs.getDouble("price_per_night"));
        r.setStatus(rs.getString("status"));
        r.setDescription(rs.getString("description"));
        r.setActive(rs.getBoolean("is_active"));
        r.setRoomTypeName(rs.getString("type_name"));
        r.setRoomTypeCode(rs.getString("type_code"));
        return r;
    }
}
