package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import utils.DBUtils;

/**
 * DAO thong ke tong hop cho Admin (/admin/stats).
 */
public class StatsDAO {

    public int countScalar(String sql) throws Exception {
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public double sumRevenue() throws Exception {
        String sql = "SELECT COALESCE(SUM("
                + "CASE "
                + "  WHEN transaction_type IN ('Deposit', 'Payment') THEN amount "
                + "  WHEN transaction_type = 'Refund' THEN -amount "
                + "  ELSE 0 "
                + "END), 0) "
                + "FROM payments WHERE status = 'Completed'";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return Math.max(0.0, rs.getDouble(1));
            }
        }
        return 0.0;
    }

    public Map<String, Integer> groupCount(String sql) throws Exception {
        Map<String, Integer> map = new LinkedHashMap<>();
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString(1), rs.getInt(2));
            }
        }
        return map;
    }

    public Map<String, List<String>> groupDetails(String sql) throws Exception {
        Map<String, List<String>> map = new LinkedHashMap<>();
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String key = rs.getString(1);
                String detail = rs.getString(2);
                map.computeIfAbsent(key, k -> new ArrayList<>()).add(detail);
            }
        }
        return map;
    }
}
