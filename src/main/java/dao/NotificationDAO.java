package dao;

import model.Notification;
import utils.AppConstants;
import utils.DBUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * DAO quan ly thong bao noi bo cho Customer (Muc 3.10 - A4).
 * Diem giao tiep chuan de ca Nguoi A va Nguoi B goi khi Booking/Stay/Payment/Loyalty thay doi.
 */
public class NotificationDAO {

    private static final Set<String> VALID_TYPES = new HashSet<>(Arrays.asList(
            AppConstants.NOTIF_BOOKING,
            AppConstants.NOTIF_DEPOSIT,
            AppConstants.NOTIF_CHECKIN,
            AppConstants.NOTIF_CANCELLATION,
            AppConstants.NOTIF_LOYALTY,
            AppConstants.NOTIF_SYSTEM
    ));

    public int create(int userId, String type, String title, String content, Integer relatedBookingId) throws Exception {
        try (Connection conn = DBUtils.getConnection()) {
            return create(conn, userId, type, title, content, relatedBookingId);
        }
    }

    public int create(Connection conn, int userId, String type, String title, String content, Integer relatedBookingId) throws Exception {
        if (userId <= 0 || title == null || title.trim().isEmpty() || content == null || content.trim().isEmpty()) {
            return 0;
        }
        String safeType = VALID_TYPES.contains(type) ? type : AppConstants.NOTIF_SYSTEM;
        if (!isTypeEnabled(conn, safeType)) {
            return 0;
        }
        String safeTitle = title.trim();
        if (safeTitle.length() > 150) {
            safeTitle = safeTitle.substring(0, 150);
        }
        String finalContent = content.trim();
        String signature = getPolicyValue(conn, "notif_footer_signature");
        if (signature != null && !signature.isEmpty() && !finalContent.contains(signature)) {
            finalContent = finalContent + " — " + signature;
        }

        String sql = "INSERT INTO notifications (user_id, notification_type, title, content, related_booking_id, is_read) "
                   + "VALUES (?, ?, ?, ?, ?, 0)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId);
            ps.setString(2, safeType);
            ps.setString(3, safeTitle);
            ps.setString(4, finalContent);
            if (relatedBookingId != null) {
                ps.setInt(5, relatedBookingId);
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    /**
     * Gui thong bao theo customer_id. Neu khach walk-in chua co tai khoan (user_id IS NULL) thi bo qua an toan.
     */
    public int createForCustomer(int customerId, String type, String title, String content, Integer relatedBookingId) throws Exception {
        try (Connection conn = DBUtils.getConnection()) {
            return createForCustomer(conn, customerId, type, title, content, relatedBookingId);
        }
    }

    public int createForCustomer(Connection conn, int customerId, String type, String title, String content, Integer relatedBookingId) throws Exception {
        Integer userId = findUserIdByCustomerId(conn, customerId);
        if (userId == null) {
            return 0;
        }
        return create(conn, userId, type, title, content, relatedBookingId);
    }

    public List<Notification> findByUserId(int userId) throws Exception {
        return findByUserId(userId, null, null);
    }

    public List<Notification> findByUserId(int userId, String type, String readFilter) throws Exception {
        List<Notification> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder(
                "SELECT notification_id, user_id, notification_type, title, content, related_booking_id, is_read, created_at "
              + "FROM notifications WHERE user_id = ? "
        );
        List<Object> params = new ArrayList<>();
        params.add(userId);

        if (type != null && !type.trim().isEmpty() && VALID_TYPES.contains(type.trim())) {
            sb.append(" AND notification_type = ? ");
            params.add(type.trim());
        }
        if ("unread".equalsIgnoreCase(readFilter)) {
            sb.append(" AND is_read = 0 ");
        } else if ("read".equalsIgnoreCase(readFilter)) {
            sb.append(" AND is_read = 1 ");
        }
        sb.append(" ORDER BY is_read ASC, created_at DESC, notification_id DESC");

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

    public int countUnreadByUserId(int userId) throws Exception {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = 0";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countTotalByUserId(int userId) throws Exception {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public boolean markAsRead(int notificationId, int userId) throws Exception {
        String sql = "UPDATE notifications SET is_read = 1 WHERE notification_id = ? AND user_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, notificationId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public int markAllAsRead(int userId) throws Exception {
        String sql = "UPDATE notifications SET is_read = 1 WHERE user_id = ? AND is_read = 0";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate();
        }
    }

    /**
     * Tu dong tao thong bao nhac lich nhan phong (CheckIn) neu khach co don Confirmed
     * sap nhan phong hom nay hoac ngay mai ma chua co thong bao nhac truoc do.
     */
    public void ensureCheckInReminders(int customerId, int userId) throws Exception {
        String sql = "SELECT b.booking_id, b.booking_code, b.check_in_date, b.room_quantity, rt.type_name "
                   + "FROM bookings b "
                   + "JOIN room_types rt ON b.room_type_id = rt.room_type_id "
                   + "WHERE b.customer_id = ? "
                   + "  AND b.status = ? "
                   + "  AND b.check_in_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 1 DAY) "
                   + "  AND NOT EXISTS ("
                   + "      SELECT 1 FROM notifications n "
                   + "      WHERE n.user_id = ? AND n.notification_type = ? AND n.related_booking_id = b.booking_id"
                   + "  )";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setString(2, AppConstants.BOOKING_CONFIRMED);
            ps.setInt(3, userId);
            ps.setString(4, AppConstants.NOTIF_CHECKIN);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int bookingId = rs.getInt("booking_id");
                    String bookingCode = rs.getString("booking_code");
                    String checkInDate = String.valueOf(rs.getDate("check_in_date"));
                    int roomQty = rs.getInt("room_quantity");
                    String typeName = rs.getString("type_name");
                    String title = "Nhắc lịch nhận phòng: " + bookingCode;
                    String content = "Đơn đặt phòng " + bookingCode + " (" + typeName + ", " + roomQty
                            + " phòng) có lịch nhận phòng vào ngày " + checkInDate
                            + ". Vui lòng chuẩn bị giấy tờ tùy thân khi làm thủ tục nhận phòng tại quầy lễ tân.";
                    create(conn, userId, AppConstants.NOTIF_CHECKIN, title, content, bookingId);
                }
            }
        }
    }

    private boolean isTypeEnabled(Connection conn, String safeType) {
        String key = null;
        if (AppConstants.NOTIF_BOOKING.equals(safeType)) key = "notif_enable_booking";
        else if (AppConstants.NOTIF_DEPOSIT.equals(safeType)) key = "notif_enable_deposit";
        else if (AppConstants.NOTIF_CHECKIN.equals(safeType)) key = "notif_enable_checkin";
        else if (AppConstants.NOTIF_CANCELLATION.equals(safeType)) key = "notif_enable_cancellation";
        else if (AppConstants.NOTIF_LOYALTY.equals(safeType)) key = "notif_enable_loyalty";
        if (key == null) return true;
        String val = getPolicyValue(conn, key);
        return val == null || !"0".equals(val.trim());
    }

    private String getPolicyValue(Connection conn, String key) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT policy_value FROM system_policies WHERE policy_key = ?")) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String v = rs.getString("policy_value");
                    return v != null ? v.trim() : null;
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private Integer findUserIdByCustomerId(Connection conn, int customerId) throws Exception {
        String sql = "SELECT user_id FROM customers WHERE customer_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int uid = rs.getInt("user_id");
                    return rs.wasNull() ? null : uid;
                }
            }
        }
        return null;
    }

    private Notification mapRow(ResultSet rs) throws Exception {
        Notification n = new Notification();
        n.setNotificationId(rs.getInt("notification_id"));
        n.setUserId(rs.getInt("user_id"));
        n.setNotificationType(rs.getString("notification_type"));
        n.setTitle(rs.getString("title"));
        n.setContent(rs.getString("content"));
        int rb = rs.getInt("related_booking_id");
        n.setRelatedBookingId(rs.wasNull() ? null : rb);
        n.setRead(rs.getBoolean("is_read"));
        n.setCreatedAt(rs.getTimestamp("created_at"));
        return n;
    }
}
