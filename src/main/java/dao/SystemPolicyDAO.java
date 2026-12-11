package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import model.SystemPolicy;
import utils.DBUtils;

/**
 * DAO quan ly chinh sach dong cua he thong (bang system_policies),
 * bao gom dat phong, huy phong, loyalty va cau hinh loai/noi dung thong bao (Muc 2.4).
 */
public class SystemPolicyDAO {

    private static final String[][] DEFAULT_NOTIFICATION_POLICIES = {
            {"notif_enable_booking",      "1",                     "Bật gửi thông báo đặt phòng (1=Bật, 0=Tắt)"},
            {"notif_enable_deposit",      "1",                     "Bật gửi thông báo đặt cọc (1=Bật, 0=Tắt)"},
            {"notif_enable_checkin",      "1",                     "Bật gửi thông báo nhắc lịch & nhận phòng (1=Bật, 0=Tắt)"},
            {"notif_enable_cancellation", "1",                     "Bật gửi thông báo hủy phòng & hoàn tiền (1=Bật, 0=Tắt)"},
            {"notif_enable_loyalty",      "1",                     "Bật gửi thông báo điểm thưởng & thăng hạng (1=Bật, 0=Tắt)"},
            {"notif_footer_signature",    "Aurore Boutique Hotel", "Chữ ký / ghi chú đính kèm cuối thông báo khách hàng"}
    };

    public void ensureNotificationPolicies() throws Exception {
        String sql = "INSERT IGNORE INTO system_policies (policy_key, policy_value, description) VALUES (?, ?, ?)";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String[] row : DEFAULT_NOTIFICATION_POLICIES) {
                ps.setString(1, row[0]);
                ps.setString(2, row[1]);
                ps.setString(3, row[2]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public List<SystemPolicy> findAll() throws Exception {
        ensureNotificationPolicies();
        List<SystemPolicy> list = new ArrayList<>();
        String sql = "SELECT policy_key, policy_value, description, updated_at FROM system_policies ORDER BY policy_key ASC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                SystemPolicy p = new SystemPolicy();
                p.setPolicyKey(rs.getString("policy_key"));
                p.setPolicyValue(rs.getString("policy_value"));
                p.setDescription(rs.getString("description"));
                p.setUpdatedAt(rs.getTimestamp("updated_at"));
                list.add(p);
            }
        }
        return list;
    }

    public boolean updatePolicy(String key, String value, Integer adminUserId) throws Exception {
        String sql = "UPDATE system_policies SET policy_value = ?, updated_at = NOW() WHERE policy_key = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            ps.setString(2, key);
            return ps.executeUpdate() > 0;
        }
    }
}
