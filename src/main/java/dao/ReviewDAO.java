package dao;

import model.Review;
import model.Stay;
import utils.AppConstants;
import utils.DBUtils;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO quan ly danh gia & phan hoi sau luu tru (Muc 3.13, 3.14 - B9).
 */
public class ReviewDAO {

    private final NotificationDAO notificationDAO = new NotificationDAO();

    public static class ReviewStats {
        private int totalVisible;
        private int totalHidden;
        private int unrepliedCount;
        private double averageRating;

        public int getTotalVisible() { return totalVisible; }
        public void setTotalVisible(int totalVisible) { this.totalVisible = totalVisible; }

        public int getTotalHidden() { return totalHidden; }
        public void setTotalHidden(int totalHidden) { this.totalHidden = totalHidden; }

        public int getUnrepliedCount() { return unrepliedCount; }
        public void setUnrepliedCount(int unrepliedCount) { this.unrepliedCount = unrepliedCount; }

        public double getAverageRating() { return averageRating; }
        public void setAverageRating(double averageRating) { this.averageRating = averageRating; }
    }

    /**
     * Lay cac luot luu tru da hoan tat (CheckedOut) thuoc customerId ma chua tung danh gia.
     */
    public List<Stay> findEligibleStaysForCustomer(int customerId) throws Exception {
        List<Stay> list = new ArrayList<>();
        String sql = "SELECT s.*, c.full_name AS customer_name, r.room_number, rt.type_name AS room_type_name "
                + "FROM stays s "
                + "JOIN customers c ON s.customer_id = c.customer_id "
                + "JOIN rooms r ON s.room_id = r.room_id "
                + "JOIN room_types rt ON r.room_type_id = rt.room_type_id "
                + "WHERE s.customer_id = ? "
                + "  AND s.status = ? "
                + "  AND NOT EXISTS (SELECT 1 FROM reviews rv WHERE rv.stay_id = s.stay_id) "
                + "ORDER BY COALESCE(s.actual_check_out, s.actual_check_in) DESC, s.stay_id DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setString(2, AppConstants.STAY_CHECKED_OUT);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Stay s = new Stay();
                    s.setStayId(rs.getInt("stay_id"));
                    s.setStayCode(rs.getString("stay_code"));
                    int bId = rs.getInt("booking_id");
                    s.setBookingId(rs.wasNull() ? null : bId);
                    s.setCustomerId(rs.getInt("customer_id"));
                    s.setRoomId(rs.getInt("room_id"));
                    s.setActualCheckIn(rs.getTimestamp("actual_check_in"));
                    s.setExpectedCheckOut(rs.getDate("expected_check_out"));
                    s.setActualCheckOut(rs.getTimestamp("actual_check_out"));
                    s.setNightlyRate(rs.getDouble("nightly_rate"));
                    s.setStatus(rs.getString("status"));
                    s.setNotes(rs.getString("notes"));
                    s.setCustomerName(rs.getString("customer_name"));
                    s.setRoomNumber(rs.getString("room_number"));
                    s.setRoomTypeName(rs.getString("room_type_name"));
                    list.add(s);
                }
            }
        }
        return list;
    }

    /**
     * Customer xem lich su danh gia cua chinh minh (bao gom ca phan hoi tu khach san).
     */
    public List<Review> findByCustomerId(int customerId) throws Exception {
        List<Review> list = new ArrayList<>();
        String sql = baseSelectSql() + " WHERE rv.customer_id = ? ORDER BY rv.created_at DESC, rv.review_id DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Tao danh gia moi cho luot luu tru da hoan tat.
     * Kiem tra chat che Data Ownership, trang thai CheckedOut va rang buoc 1 lan/stay.
     */
    public int createReview(int stayId, int customerId, int rating, String comment) throws Exception {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Số sao đánh giá phải từ 1 đến 5.");
        }
        String cleanComment = comment != null ? comment.trim() : "";
        if (cleanComment.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập nhận xét bằng văn bản về trải nghiệm lưu trú.");
        }
        if (cleanComment.length() > 2000) {
            throw new IllegalArgumentException("Nội dung nhận xét không được vượt quá 2000 ký tự.");
        }

        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            String staySql = "SELECT stay_id, customer_id, status FROM stays WHERE stay_id = ? FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(staySql)) {
                ps.setInt(1, stayId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Không tìm thấy phiếu lưu trú để đánh giá.");
                    }
                    int ownerCustomerId = rs.getInt("customer_id");
                    String stayStatus = rs.getString("status");
                    if (ownerCustomerId != customerId) {
                        throw new SecurityException("Bạn không có quyền đánh giá lượt lưu trú của khách hàng khác.");
                    }
                    if (!AppConstants.STAY_CHECKED_OUT.equals(stayStatus)) {
                        throw new IllegalStateException("Chỉ được gửi đánh giá sau khi đã hoàn tất trả phòng (CheckedOut).");
                    }
                }
            }

            String dupSql = "SELECT 1 FROM reviews WHERE stay_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(dupSql)) {
                ps.setInt(1, stayId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalStateException("Mỗi lượt lưu trú chỉ được đánh giá một lần.");
                    }
                }
            }

            String insSql = "INSERT INTO reviews (stay_id, customer_id, rating, comment, status) VALUES (?, ?, ?, ?, ?)";
            int reviewId = 0;
            try (PreparedStatement ps = conn.prepareStatement(insSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, stayId);
                ps.setInt(2, customerId);
                ps.setInt(3, rating);
                ps.setString(4, cleanComment);
                ps.setString(5, AppConstants.REVIEW_VISIBLE);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        reviewId = keys.getInt(1);
                    }
                }
            }

            conn.commit();
            return reviewId;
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
     * Staff/Admin tim kiem & loc danh gia (Muc 3.13 & 3.14).
     */
    public List<Review> searchReviews(String keyword, Integer rating, String status, String replyFilter,
                                      Integer roomTypeId, Date dateFrom, Date dateTo) throws Exception {
        List<Review> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder(baseSelectSql() + " WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = "%" + keyword.trim() + "%";
            sb.append(" AND (c.full_name LIKE ? OR rv.comment LIKE ? OR rv.staff_reply LIKE ? "
                    + "      OR s.stay_code LIKE ? OR r.room_number LIKE ? OR rt.type_name LIKE ?) ");
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (rating != null && rating >= 1 && rating <= 5) {
            sb.append(" AND rv.rating = ? ");
            params.add(rating);
        }
        if (status != null && !status.trim().isEmpty()) {
            sb.append(" AND rv.status = ? ");
            params.add(status.trim());
        }
        if ("replied".equalsIgnoreCase(replyFilter)) {
            sb.append(" AND rv.staff_reply IS NOT NULL AND TRIM(rv.staff_reply) <> '' ");
        } else if ("unreplied".equalsIgnoreCase(replyFilter)) {
            sb.append(" AND (rv.staff_reply IS NULL OR TRIM(rv.staff_reply) = '') ");
        }
        if (roomTypeId != null) {
            sb.append(" AND rt.room_type_id = ? ");
            params.add(roomTypeId);
        }
        if (dateFrom != null) {
            sb.append(" AND DATE(rv.created_at) >= ? ");
            params.add(dateFrom);
        }
        if (dateTo != null) {
            sb.append(" AND DATE(rv.created_at) <= ? ");
            params.add(dateTo);
        }

        sb.append(" ORDER BY rv.created_at DESC, rv.review_id DESC");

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

    public Review findById(int reviewId) throws Exception {
        String sql = baseSelectSql() + " WHERE rv.review_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reviewId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Staff/Admin gui hoac cap nhat phan hoi cho danh gia cua khach hang.
     */
    public boolean replyToReview(int reviewId, int staffUserId, String replyText) throws Exception {
        String cleanReply = replyText != null ? replyText.trim() : "";
        if (cleanReply.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập nội dung phản hồi.");
        }
        if (cleanReply.length() > 2000) {
            throw new IllegalArgumentException("Nội dung phản hồi không được vượt quá 2000 ký tự.");
        }

        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            int customerId = 0;
            Integer bookingId = null;
            String stayCode = "";
            String findSql = "SELECT rv.customer_id, s.stay_code, s.booking_id "
                    + "FROM reviews rv JOIN stays s ON rv.stay_id = s.stay_id WHERE rv.review_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(findSql)) {
                ps.setInt(1, reviewId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Không tìm thấy đánh giá.");
                    }
                    customerId = rs.getInt("customer_id");
                    stayCode = rs.getString("stay_code");
                    int bId = rs.getInt("booking_id");
                    bookingId = rs.wasNull() ? null : bId;
                }
            }

            String updSql = "UPDATE reviews SET staff_reply = ?, replied_by = ?, replied_at = NOW() WHERE review_id = ?";
            boolean ok;
            try (PreparedStatement ps = conn.prepareStatement(updSql)) {
                ps.setString(1, cleanReply);
                ps.setInt(2, staffUserId);
                ps.setInt(3, reviewId);
                ok = ps.executeUpdate() > 0;
            }

            if (ok && customerId > 0) {
                notificationDAO.createForCustomer(
                        conn,
                        customerId,
                        AppConstants.NOTIF_SYSTEM,
                        "Phản hồi đánh giá lưu trú " + stayCode,
                        "Khách sạn Aurore đã phản hồi đánh giá của bạn cho lượt lưu trú " + stayCode + ": \"" + cleanReply + "\"",
                        bookingId
                );
            }

            conn.commit();
            return ok;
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
     * Admin kiem duyet an/hien danh gia (Visible / Hidden).
     */
    public boolean updateStatus(int reviewId, String status) throws Exception {
        if (!AppConstants.REVIEW_VISIBLE.equals(status) && !AppConstants.REVIEW_HIDDEN.equals(status)) {
            throw new IllegalArgumentException("Trạng thái kiểm duyệt không hợp lệ: " + status);
        }
        String sql = "UPDATE reviews SET status = ? WHERE review_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, reviewId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Lay danh sach danh gia Visible theo tung hang phong de hien thi tren /rooms va /home.
     */
    public Map<Integer, List<Review>> findVisibleGroupedByRoomType(int limitPerType) throws Exception {
        Map<Integer, List<Review>> grouped = new LinkedHashMap<>();
        String sql = baseSelectSql()
                + " WHERE rv.status = ? "
                + " ORDER BY rv.created_at DESC, rv.review_id DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, AppConstants.REVIEW_VISIBLE);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Review rv = mapRow(rs);
                    List<Review> list = grouped.computeIfAbsent(rv.getRoomTypeId(), k -> new ArrayList<>());
                    if (limitPerType <= 0 || list.size() < limitPerType) {
                        list.add(rv);
                    }
                }
            }
        }
        return grouped;
    }

    public List<Review> findRecentVisible(int limit) throws Exception {
        List<Review> list = new ArrayList<>();
        String sql = baseSelectSql() + " WHERE rv.status = ? ORDER BY rv.created_at DESC, rv.review_id DESC LIMIT ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, AppConstants.REVIEW_VISIBLE);
            ps.setInt(2, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public ReviewStats getOverallStats() throws Exception {
        ReviewStats stats = new ReviewStats();
        String sql = "SELECT "
                + "  SUM(CASE WHEN status = 'Visible' THEN 1 ELSE 0 END) AS visible_cnt, "
                + "  SUM(CASE WHEN status = 'Hidden' THEN 1 ELSE 0 END) AS hidden_cnt, "
                + "  SUM(CASE WHEN staff_reply IS NULL OR TRIM(staff_reply) = '' THEN 1 ELSE 0 END) AS unreplied_cnt, "
                + "  COALESCE(AVG(CASE WHEN status = 'Visible' THEN rating END), 0) AS avg_rating "
                + "FROM reviews";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                stats.setTotalVisible(rs.getInt("visible_cnt"));
                stats.setTotalHidden(rs.getInt("hidden_cnt"));
                stats.setUnrepliedCount(rs.getInt("unreplied_cnt"));
                stats.setAverageRating(rs.getDouble("avg_rating"));
            }
        }
        return stats;
    }

    public Map<Integer, double[]> getRatingSummaryByRoomType() throws Exception {
        Map<Integer, double[]> map = new HashMap<>();
        String sql = "SELECT rt.room_type_id, COALESCE(AVG(rv.rating), 0) AS avg_rating, COUNT(rv.review_id) AS rev_cnt "
                + "FROM room_types rt "
                + "LEFT JOIN rooms r ON r.room_type_id = rt.room_type_id "
                + "LEFT JOIN stays s ON s.room_id = r.room_id "
                + "LEFT JOIN reviews rv ON rv.stay_id = s.stay_id AND rv.status = 'Visible' "
                + "GROUP BY rt.room_type_id";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getInt("room_type_id"),
                        new double[]{rs.getDouble("avg_rating"), rs.getInt("rev_cnt")});
            }
        }
        return map;
    }

    private String baseSelectSql() {
        return "SELECT rv.review_id, rv.stay_id, rv.customer_id, rv.rating, rv.comment, "
                + "       rv.staff_reply, rv.replied_by, rv.replied_at, rv.status, rv.created_at, "
                + "       c.full_name AS customer_name, "
                + "       s.stay_code, s.actual_check_in, s.actual_check_out, "
                + "       r.room_number, rt.room_type_id, rt.type_name AS room_type_name, "
                + "       u.full_name AS replied_by_name, u.role AS replied_by_role "
                + "FROM reviews rv "
                + "JOIN stays s ON rv.stay_id = s.stay_id "
                + "JOIN customers c ON rv.customer_id = c.customer_id "
                + "JOIN rooms r ON s.room_id = r.room_id "
                + "JOIN room_types rt ON r.room_type_id = rt.room_type_id "
                + "LEFT JOIN users u ON rv.replied_by = u.user_id";
    }

    private Review mapRow(ResultSet rs) throws Exception {
        Review rv = new Review();
        rv.setReviewId(rs.getInt("review_id"));
        rv.setStayId(rs.getInt("stay_id"));
        rv.setCustomerId(rs.getInt("customer_id"));
        rv.setRating(rs.getInt("rating"));
        rv.setComment(rs.getString("comment"));
        rv.setStaffReply(rs.getString("staff_reply"));
        int repliedBy = rs.getInt("replied_by");
        rv.setRepliedBy(rs.wasNull() ? null : repliedBy);
        rv.setRepliedAt(rs.getTimestamp("replied_at"));
        rv.setStatus(rs.getString("status"));
        rv.setCreatedAt(rs.getTimestamp("created_at"));
        rv.setCustomerName(rs.getString("customer_name"));
        rv.setStayCode(rs.getString("stay_code"));
        rv.setActualCheckIn(rs.getTimestamp("actual_check_in"));
        rv.setActualCheckOut(rs.getTimestamp("actual_check_out"));
        rv.setRoomNumber(rs.getString("room_number"));
        rv.setRoomTypeId(rs.getInt("room_type_id"));
        rv.setRoomTypeName(rs.getString("room_type_name"));
        rv.setRepliedByName(rs.getString("replied_by_name"));
        rv.setRepliedByRole(rs.getString("replied_by_role"));
        return rv;
    }
}
