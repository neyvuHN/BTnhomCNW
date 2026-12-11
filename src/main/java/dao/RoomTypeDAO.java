package dao;

import model.RoomType;
import utils.DBUtils;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RoomTypeDAO {

    public List<RoomType> findAllActive() throws Exception {
        List<RoomType> list = new ArrayList<>();
        String sql = "SELECT rt.room_type_id, rt.type_code, rt.type_name, rt.description, rt.standard_capacity, "
                + "rt.amenities, rt.base_price, rt.image_url, rt.is_active, rt.created_at, "
                + "COALESCE((SELECT AVG(rv.rating) FROM reviews rv "
                + "          JOIN stays st ON rv.stay_id = st.stay_id "
                + "          JOIN rooms r3 ON st.room_id = r3.room_id "
                + "          WHERE r3.room_type_id = rt.room_type_id AND rv.status = 'Visible'), 0) AS avg_rating, "
                + "(SELECT COUNT(*) FROM reviews rv "
                + " JOIN stays st ON rv.stay_id = st.stay_id "
                + " JOIN rooms r3 ON st.room_id = r3.room_id "
                + " WHERE r3.room_type_id = rt.room_type_id AND rv.status = 'Visible') AS review_count "
                + "FROM room_types rt WHERE rt.is_active = 1 ORDER BY rt.base_price ASC";
        try (Connection conn = DBUtils.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RoomType rt = mapRow(rs);
                rt.setAverageRating(rs.getDouble("avg_rating"));
                rt.setReviewCount(rs.getInt("review_count"));
                list.add(rt);
            }
        }
        return list;
    }

    /**
     * Trich xuat danh sach tien nghi doc nhat tu cac hang phong dang kinh doanh (phuc vu bo loc B6).
     */
    public List<String> findAllDistinctAmenities() throws Exception {
        Map<String, String> unique = new LinkedHashMap<>();
        String sql = "SELECT amenities FROM room_types WHERE is_active = 1 AND amenities IS NOT NULL AND amenities <> ''";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String raw = rs.getString("amenities");
                if (raw == null) continue;
                for (String token : raw.split(",")) {
                    String trimmed = token.trim();
                    if (!trimmed.isEmpty()) {
                        String key = trimmed.toLowerCase(Locale.ROOT);
                        unique.putIfAbsent(key, trimmed);
                    }
                }
            }
        }
        return new ArrayList<>(unique.values());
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

    public List<RoomType> searchAvailable(Date checkIn, Date checkOut, int guests, int roomQty,
                                          Integer roomTypeId, Double maxPrice, String sortBy) throws Exception {
        return searchAvailable(checkIn, checkOut, guests, roomQty, roomTypeId, maxPrice, null, false, sortBy);
    }

    /**
     * Tim kiem & de xuat hang phong kha dung theo khoang ngay [checkIn, checkOut),
     * so khach, so luong phong, ngan sach va tien nghi mong muon (Muc 3.6 & 3.12 - B6).
     */
    public List<RoomType> searchAvailable(Date checkIn, Date checkOut, int guests, int roomQty,
                                          Integer roomTypeId, Double maxPrice,
                                          List<String> preferredAmenities, boolean requireAllAmenities,
                                          String sortBy) throws Exception {
        List<RoomType> result = new ArrayList<>();
        String sql = "SELECT rt.room_type_id, rt.type_code, rt.type_name, rt.description, rt.standard_capacity, "
                + "       rt.amenities, rt.base_price, rt.image_url, rt.is_active, rt.created_at, "
                + "       (SELECT COUNT(*) FROM rooms r "
                + "        WHERE r.room_type_id = rt.room_type_id AND r.is_active = 1 "
                + "          AND r.status IN ('Available', 'Occupied')) AS usable_rooms, "
                + "       COALESCE((SELECT SUM(GREATEST(0, b.room_quantity - (SELECT COUNT(*) FROM stays s0 WHERE s0.booking_id = b.booking_id))) "
                + "                 FROM bookings b "
                + "                 WHERE b.room_type_id = rt.room_type_id "
                + "                   AND ( "
                + "                        (b.status = 'Confirmed' AND (b.paid_deposit >= b.required_deposit OR b.deposit_due_at IS NULL OR b.deposit_due_at > NOW())) "
                + "                     OR (b.status = 'Pending' AND (b.hold_expires_at IS NULL OR b.hold_expires_at > NOW())) "
                + "                     OR b.status = 'CheckedIn' "
                + "                   ) "
                + "                   AND b.check_in_date < ? AND b.check_out_date > ?), 0) AS booked_qty, "
                + "       (SELECT COUNT(*) FROM stays s JOIN rooms r2 ON s.room_id = r2.room_id "
                + "        WHERE r2.room_type_id = rt.room_type_id AND s.status = 'CheckedIn' "
                + "          AND DATE(s.actual_check_in) < ? "
                + "          AND GREATEST(s.expected_check_out, DATE_ADD(CURDATE(), INTERVAL 1 DAY)) > ?) AS stayed_qty, "
                + "       COALESCE((SELECT AVG(rv.rating) FROM reviews rv "
                + "                 JOIN stays st ON rv.stay_id = st.stay_id "
                + "                 JOIN rooms r3 ON st.room_id = r3.room_id "
                + "                 WHERE r3.room_type_id = rt.room_type_id AND rv.status = 'Visible'), 0) AS avg_rating, "
                + "       (SELECT COUNT(*) FROM reviews rv "
                + "        JOIN stays st ON rv.stay_id = st.stay_id "
                + "        JOIN rooms r3 ON st.room_id = r3.room_id "
                + "        WHERE r3.room_type_id = rt.room_type_id AND rv.status = 'Visible') AS review_count "
                + "FROM room_types rt "
                + "WHERE rt.is_active = 1 "
                + "  AND (rt.standard_capacity * ?) >= ? ";

        StringBuilder sb = new StringBuilder(sql);
        if (roomTypeId != null) {
            sb.append(" AND rt.room_type_id = ? ");
        }
        if (maxPrice != null && maxPrice > 0) {
            sb.append(" AND rt.base_price <= ? ");
        }
        sb.append(" ORDER BY rt.base_price ASC");

        List<String> cleanPreferred = new ArrayList<>();
        if (preferredAmenities != null) {
            for (String a : preferredAmenities) {
                if (a != null && !a.trim().isEmpty()) {
                    cleanPreferred.add(a.trim());
                }
            }
        }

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
            if (maxPrice != null && maxPrice > 0) {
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
                    rt.setAverageRating(rs.getDouble("avg_rating"));
                    rt.setReviewCount(rs.getInt("review_count"));

                    if (available < roomQty) {
                        continue;
                    }

                    int matchedAmenities = countMatchedAmenities(rt.getAmenities(), cleanPreferred);
                    rt.setMatchedAmenitiesCount(matchedAmenities);
                    if (requireAllAmenities && !cleanPreferred.isEmpty() && matchedAmenities < cleanPreferred.size()) {
                        continue;
                    }
                    result.add(rt);
                }
            }
        }

        double minBasePrice = result.stream().mapToDouble(RoomType::getBasePrice).min().orElse(0);
        for (RoomType rt : result) {
            scoreRecommendation(rt, guests, roomQty, maxPrice, cleanPreferred, minBasePrice, sortBy);
        }

        if ("recommended".equals(sortBy)) {
            result.sort(Comparator
                    .comparingInt(RoomType::getMatchScore).reversed()
                    .thenComparing(Comparator.comparingInt(RoomType::getMatchedAmenitiesCount).reversed())
                    .thenComparingDouble(RoomType::getBasePrice));
        } else if ("capacity_fit".equals(sortBy)) {
            result.sort(Comparator
                    .comparingInt((RoomType rt) -> Math.abs(rt.getStandardCapacity() * roomQty - guests))
                    .thenComparingDouble(RoomType::getBasePrice));
        } else if ("amenities_fit".equals(sortBy)) {
            result.sort(Comparator
                    .comparingInt(RoomType::getMatchedAmenitiesCount).reversed()
                    .thenComparing(Comparator.comparingInt((RoomType rt) -> countTotalAmenities(rt.getAmenities())).reversed())
                    .thenComparingDouble(RoomType::getBasePrice));
        } else if ("budget_fit".equals(sortBy) && maxPrice != null && maxPrice > 0) {
            result.sort(Comparator
                    .comparingDouble((RoomType rt) -> Math.abs(maxPrice - rt.getBasePrice()))
                    .thenComparing(Comparator.comparingInt(RoomType::getMatchScore).reversed()));
        } else {
            result.sort(Comparator
                    .comparingDouble(RoomType::getBasePrice)
                    .thenComparing(Comparator.comparingInt(RoomType::getMatchScore).reversed()));
        }
        return result;
    }

    private void scoreRecommendation(RoomType rt, int guests, int roomQty, Double maxPrice,
                                     List<String> preferredAmenities, double minBasePrice, String sortBy) {
        int totalCap = rt.getStandardCapacity() * roomQty;
        int waste = Math.max(0, totalCap - guests);
        int capScore = waste == 0 ? 35 : (waste == 1 ? 29 : (waste == 2 ? 22 : Math.max(8, 35 - waste * 6)));

        int budgetScore;
        if (maxPrice != null && maxPrice > 0) {
            double ratio = Math.min(1.0, rt.getBasePrice() / maxPrice);
            if ("budget_fit".equals(sortBy)) {
                budgetScore = Math.max(10, (int) Math.round(30 - (1.0 - ratio) * 24));
            } else {
                budgetScore = Math.max(15, (int) Math.round(30 - (1.0 - ratio) * 12));
            }
        } else if (minBasePrice > 0) {
            double priceFactor = minBasePrice / Math.max(1.0, rt.getBasePrice());
            budgetScore = Math.max(14, Math.min(30, (int) Math.round(14 + 16 * priceFactor)));
        } else {
            budgetScore = 22;
        }

        int totalAmen = countTotalAmenities(rt.getAmenities());
        int amenScore;
        if (!preferredAmenities.isEmpty()) {
            amenScore = (int) Math.round(25.0 * rt.getMatchedAmenitiesCount() / preferredAmenities.size());
        } else {
            amenScore = Math.min(25, totalAmen * 4);
        }

        int bonusScore = Math.min(5, rt.getAvailableCount())
                + (rt.getReviewCount() > 0 ? (int) Math.round(rt.getAverageRating()) : 2);
        bonusScore = Math.min(10, bonusScore);

        int totalScore = Math.min(100, capScore + budgetScore + amenScore + bonusScore);
        rt.setMatchScore(totalScore);

        List<String> reasons = new ArrayList<>();
        if (waste == 0) {
            reasons.add("Vừa khít " + guests + " khách");
        } else if (waste <= 1) {
            reasons.add("Phù hợp " + guests + " khách");
        }
        if (maxPrice != null && maxPrice > 0) {
            reasons.add("Trong ngân sách");
        } else if (minBasePrice > 0 && Math.abs(rt.getBasePrice() - minBasePrice) < 1.0) {
            reasons.add("Giá tốt nhất");
        }
        if (!preferredAmenities.isEmpty() && rt.getMatchedAmenitiesCount() > 0) {
            reasons.add("Đáp ứng " + rt.getMatchedAmenitiesCount() + "/" + preferredAmenities.size() + " tiện nghi");
        } else if (totalAmen >= 5) {
            reasons.add("Nhiều tiện nghi (" + totalAmen + ")");
        }
        if (rt.getReviewCount() > 0 && rt.getAverageRating() >= 4.0) {
            reasons.add(String.format(Locale.US, "%.1f★", rt.getAverageRating()));
        }
        rt.setMatchSummary(reasons.isEmpty() ? "Sẵn sàng phục vụ" : String.join(" · ", reasons));
    }

    private int countMatchedAmenities(String amenitiesStr, List<String> preferredAmenities) {
        if (amenitiesStr == null || amenitiesStr.trim().isEmpty() || preferredAmenities == null || preferredAmenities.isEmpty()) {
            return 0;
        }
        String lower = amenitiesStr.toLowerCase(Locale.ROOT);
        int count = 0;
        for (String pref : preferredAmenities) {
            if (lower.contains(pref.toLowerCase(Locale.ROOT))) {
                count++;
            }
        }
        return count;
    }

    private int countTotalAmenities(String amenitiesStr) {
        if (amenitiesStr == null || amenitiesStr.trim().isEmpty()) {
            return 0;
        }
        int count = 0;
        for (String t : amenitiesStr.split(",")) {
            if (!t.trim().isEmpty()) {
                count++;
            }
        }
        return count;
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
