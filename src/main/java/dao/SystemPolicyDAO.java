package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import model.SystemPolicy;
import utils.DBUtils;

/**
 * DAO quan ly chinh sach dong cua he thong (bang system_policies).
 */
public class SystemPolicyDAO {

    public List<SystemPolicy> findAll() throws Exception {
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
