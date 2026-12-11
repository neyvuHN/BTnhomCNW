package dao;

import model.RoomType;
import utils.DBUtils;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RoomTypeDAO {

    public List<RoomType> findAllActive() throws Exception {
        List<RoomType> list = new ArrayList<>();
        String sql = "SELECT room_type_id, type_code, type_name, description, standard_capacity, "
                + "amenities, base_price, image_url, is_active, created_at "
                + "FROM room_types WHERE is_active = 1 ORDER BY base_price ASC";
        try (Connection conn = DBUtils.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<RoomType> search(String keyword, Boolean activeOnly) throws Exception {
        List<RoomType> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder(
                "SELECT room_type_id, type_code, type_name, description, standard_capacity, "
                + "amenities, base_price, image_url, is_active, created_at "
                + "FROM room_types WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = "%" + keyword.trim() + "%";
            sb.append(" AND (type_code LIKE ? OR type_name LIKE ? OR amenities LIKE ?) ");
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (activeOnly != null) {
            sb.append(" AND is_active = ? ");
            params.add(activeOnly ? 1 : 0);
        }
        sb.append(" ORDER BY is_active DESC, base_price ASC");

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

    public RoomType findById(int roomTypeId) throws Exception {
        String sql = "SELECT room_type_id, type_code, type_name, description, standard_capacity, "
                + "amenities, base_price, image_url, is_active, created_at "
                + "FROM room_types WHERE room_type_id = ?";
        try (Connection conn = DBUtils.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomTypeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByTypeCode(String typeCode, Integer excludeId) throws Exception {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM room_types WHERE type_code = ?"
                : "SELECT COUNT(*) FROM room_types WHERE type_code = ? AND room_type_id <> ?";
        try (Connection conn = DBUtils.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, typeCode);
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int insert(RoomType rt) throws Exception {
        String sql = "INSERT INTO room_types (type_code, type_name, description, standard_capacity, amenities, base_price, image_url, is_active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtils.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, rt.getTypeCode());
            ps.setString(2, rt.getTypeName());
            ps.setString(3, rt.getDescription());
            ps.setInt(4, rt.getStandardCapacity());
            ps.setString(5, rt.getAmenities());
            ps.setDouble(6, rt.getBasePrice());
            ps.setString(7, rt.getImageUrl());
            ps.setBoolean(8, rt.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean update(RoomType rt) throws Exception {
        String sql = "UPDATE room_types SET type_code = ?, type_name = ?, description = ?, standard_capacity = ?, "
                + "amenities = ?, base_price = ?, image_url = ?, is_active = ? WHERE room_type_id = ?";
        try (Connection conn = DBUtils.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rt.getTypeCode());
            ps.setString(2, rt.getTypeName());
            ps.setString(3, rt.getDescription());
            ps.setInt(4, rt.getStandardCapacity());
            ps.setString(5, rt.getAmenities());
            ps.setDouble(6, rt.getBasePrice());
            ps.setString(7, rt.getImageUrl());
            ps.setBoolean(8, rt.isActive());
            ps.setInt(9, rt.getRoomTypeId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean toggleActive(int roomTypeId, boolean active) throws Exception {
        String sql = "UPDATE room_types SET is_active = ? WHERE room_type_id = ?";
        try (Connection conn = DBUtils.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, roomTypeId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isUsed(int roomTypeId) throws Exception {
        String sql = "SELECT ((SELECT COUNT(*) FROM rooms WHERE room_type_id = ?) + "
                + "(SELECT COUNT(*) FROM bookings WHERE room_type_id = ?)) AS ref_count";
        try (Connection conn = DBUtils.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomTypeId);
            ps.setInt(2, roomTypeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt("ref_count") > 0;
            }
        }
    }

    public boolean deleteIfUnused(int roomTypeId) throws Exception {
        if (isUsed(roomTypeId)) {
            return false;
        }
        String sql = "DELETE FROM room_types WHERE room_type_id = ?";
        try (Connection conn = DBUtils.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomTypeId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countActiveRooms() throws Exception {
        String sql = "SELECT COUNT(*) FROM rooms WHERE is_active = 1";
        try (Connection conn = DBUtils.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * Tim kiem & de xuat hang phong kha dung theo khoang ngay [checkIn, checkOut),
     * so khach, so luong phong va ngan sach (Muc 3.6 & 3.12).
     */
    public List<RoomType> searchAvailable(Date checkIn, Date checkOut, int guests, int roomQty,
            Integer roomTypeId, Double maxPrice, String sortBy) throws Exception {
        List<RoomType> result = new ArrayList<>();
        String sql = "SELECT rt.room_type_id, rt.type_code, rt.type_name, rt.description, rt.standard_capacity, " +
                "       rt.amenities, rt.base_price, rt.image_url, rt.is_active, rt.created_at, " +
                "       (SELECT COUNT(*) FROM rooms r " +
                "        WHERE r.room_type_id = rt.room_type_id AND r.is_active = 1 " +
                "          AND r.status IN ('Available', 'Occupied')) AS usable_rooms, " +
                "       COALESCE((SELECT SUM(b.room_quantity) FROM bookings b " +
                "                 WHERE b.room_type_id = rt.room_type_id " +
                "                   AND (b.status = 'Confirmed' OR (b.status = 'Pending' AND (b.hold_expires_at IS NULL OR b.hold_expires_at > NOW()))) "
                +
                "                   AND b.check_in_date < ? AND b.check_out_date > ?), 0) AS booked_qty, " +
                "       (SELECT COUNT(*) FROM stays s JOIN rooms r2 ON s.room_id = r2.room_id " +
                "        WHERE r2.room_type_id = rt.room_type_id AND s.status = 'CheckedIn' " +
                "          AND DATE(s.actual_check_in) < ? AND s.expected_check_out > ?) AS stayed_qty " +
                "FROM room_types rt " +
                "WHERE rt.is_active = 1 " +
                "  AND (rt.standard_capacity * ?) >= ? ";

        StringBuilder sb = new StringBuilder(sql);
        if (roomTypeId != null) {
            sb.append(" AND rt.room_type_id = ? ");
        }
        if (maxPrice != null) {
            sb.append(" AND rt.base_price <= ? ");
        }
        sb.append(" ORDER BY rt.base_price ASC");

        try (Connection conn = DBUtils.getConnection();
                PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            int idx = 1;
            ps.setDate(idx++, checkOut);
            ps.setDate(idx++, checkIn);
            ps.setDate(idx++, checkOut);
            ps.setDate(idx++, checkIn);
            ps.setInt(idx++, roomQty);
            ps.setInt(idx++, guests);
            if (roomTypeId != null) {
                ps.setInt(idx++, roomTypeId);
            }
            if (maxPrice != null) {
                ps.setDouble(idx++, maxPrice);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RoomType rt = mapRow(rs);
                    int usable = rs.getInt("usable_rooms");
                    int booked = rs.getInt("booked_qty");
                    int stayed = rs.getInt("stayed_qty");
                    int available = Math.max(0, usable - booked - stayed);
                    rt.setAvailableCount(available);
                    if (available >= roomQty) {
                        result.add(rt);
                    }
                }
            }
        }

        if ("capacity_fit".equals(sortBy)) {
            result.sort(Comparator
                    .comparingInt((RoomType rt) -> Math.abs(rt.getStandardCapacity() * roomQty - guests))
                    .thenComparingDouble(RoomType::getBasePrice));
        } else if ("budget_fit".equals(sortBy) && maxPrice != null) {
            result.sort(Comparator
                    .comparingDouble((RoomType rt) -> Math.abs(maxPrice - rt.getBasePrice()))
                    .thenComparingDouble(RoomType::getBasePrice));
        }
        return result;
    }

    private RoomType mapRow(ResultSet rs) throws Exception {
        RoomType rt = new RoomType();
        rt.setRoomTypeId(rs.getInt("room_type_id"));
        rt.setTypeCode(rs.getString("type_code"));
        rt.setTypeName(rs.getString("type_name"));
        rt.setDescription(rs.getString("description"));
        rt.setStandardCapacity(rs.getInt("standard_capacity"));
        rt.setAmenities(rs.getString("amenities"));
        rt.setBasePrice(rs.getDouble("base_price"));
        rt.setImageUrl(rs.getString("image_url"));
        rt.setActive(rs.getBoolean("is_active"));
        rt.setCreatedAt(rs.getTimestamp("created_at"));
        return rt;
    }
}
