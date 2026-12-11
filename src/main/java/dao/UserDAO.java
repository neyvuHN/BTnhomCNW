package dao;

import model.User;
import utils.AppConstants;
import utils.DBUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User checkLogin(String username, String password) throws Exception {
        String sql = "SELECT user_id, username, password, full_name, email, phone, role, status, created_at, updated_at "
                   + "FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public User findById(int userId) throws Exception {
        String sql = "SELECT user_id, username, password, full_name, email, phone, role, status, created_at, updated_at "
                   + "FROM users WHERE user_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean isActive(User user) {
        return user != null && AppConstants.USER_ACTIVE.equalsIgnoreCase(user.getStatus());
    }

    public boolean existsByUsername(String username, Integer excludeUserId) throws Exception {
        String sql = excludeUserId == null
                ? "SELECT COUNT(*) FROM users WHERE username = ?"
                : "SELECT COUNT(*) FROM users WHERE username = ? AND user_id <> ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            if (excludeUserId != null) {
                ps.setInt(2, excludeUserId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean existsByEmail(String email, Integer excludeUserId) throws Exception {
        String sql = excludeUserId == null
                ? "SELECT COUNT(*) FROM users WHERE email = ?"
                : "SELECT COUNT(*) FROM users WHERE email = ? AND user_id <> ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            if (excludeUserId != null) {
                ps.setInt(2, excludeUserId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Dang ky tai khoan Customer (Muc 3.1): luon gan role Customer va tu tao ho so khach hang.
     */
    public int registerCustomer(User user) throws Exception {
        user.setRole(AppConstants.ROLE_CUSTOMER);
        user.setStatus(AppConstants.USER_ACTIVE);
        return insertUserWithOptionalCustomer(user);
    }

    /**
     * Admin tao tai khoan moi theo vai tro duoc cap (Muc 2.4).
     */
    public int insertUserByAdmin(User user) throws Exception {
        return insertUserWithOptionalCustomer(user);
    }

    private int insertUserWithOptionalCustomer(User user) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            String insertUserSql = "INSERT INTO users (username, password, full_name, email, phone, role, status) " +
                                   "VALUES (?, ?, ?, ?, ?, ?, ?)";
            int newUserId = 0;
            try (PreparedStatement ps = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, user.getUsername());
                ps.setString(2, user.getPassword());
                ps.setString(3, user.getFullName());
                ps.setString(4, user.getEmail());
                ps.setString(5, user.getPhone());
                ps.setString(6, user.getRole());
                ps.setString(7, user.getStatus() != null ? user.getStatus() : AppConstants.USER_ACTIVE);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        newUserId = keys.getInt(1);
                    }
                }
            }

            if (newUserId > 0 && AppConstants.ROLE_CUSTOMER.equalsIgnoreCase(user.getRole())) {
                createLinkedCustomer(conn, newUserId, user.getFullName(), user.getPhone(), user.getEmail());
            }

            conn.commit();
            return newUserId;
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private void createLinkedCustomer(Connection conn, int userId, String fullName, String phone, String email) throws Exception {
        String sql = "INSERT INTO customers (user_id, full_name, phone, email, loyalty_tier, next_year_tier, annual_spending, spending_year, loyalty_points) " +
                     "VALUES (?, ?, ?, ?, ?, ?, 0.00, ?, 0)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, fullName);
            ps.setString(3, phone != null && !phone.trim().isEmpty() ? phone.trim() : "");
            ps.setString(4, email);
            ps.setString(5, AppConstants.TIER_MEMBER);
            ps.setString(6, AppConstants.TIER_MEMBER);
            ps.setInt(7, LocalDate.now().getYear());
            ps.executeUpdate();
        }
    }

    public List<User> search(String keyword, String role, String status) throws Exception {
        List<User> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder(
                "SELECT user_id, username, password, full_name, email, phone, role, status, created_at, updated_at " +
                "FROM users WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = "%" + keyword.trim() + "%";
            sb.append(" AND (username LIKE ? OR full_name LIKE ? OR email LIKE ? OR phone LIKE ?) ");
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (role != null && !role.trim().isEmpty()) {
            sb.append(" AND role = ? ");
            params.add(role.trim());
        }
        if (status != null && !status.trim().isEmpty()) {
            sb.append(" AND status = ? ");
            params.add(status.trim());
        }
        sb.append(" ORDER BY FIELD(role, 'Admin', 'Staff', 'Customer'), created_at DESC");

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

    public boolean updateProfile(int userId, String fullName, String email, String phone) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            String updUser = "UPDATE users SET full_name = ?, email = ?, phone = ? WHERE user_id = ?";
            int updated;
            try (PreparedStatement ps = conn.prepareStatement(updUser)) {
                ps.setString(1, fullName);
                ps.setString(2, email);
                ps.setString(3, phone);
                ps.setInt(4, userId);
                updated = ps.executeUpdate();
            }

            String updCustomer = "UPDATE customers SET full_name = ?, email = ?, phone = COALESCE(NULLIF(?, ''), phone) WHERE user_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updCustomer)) {
                ps.setString(1, fullName);
                ps.setString(2, email);
                ps.setString(3, phone);
                ps.setInt(4, userId);
                ps.executeUpdate();
            }

            conn.commit();
            return updated > 0;
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    public boolean changePassword(int userId, String currentPassword, String newPassword) throws Exception {
        String sql = "UPDATE users SET password = ? WHERE user_id = ? AND password = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, userId);
            ps.setString(3, currentPassword);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateUserByAdmin(User user) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            String sql = "UPDATE users SET full_name = ?, email = ?, phone = ?, role = ?, status = ? WHERE user_id = ?";
            int rows;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, user.getFullName());
                ps.setString(2, user.getEmail());
                ps.setString(3, user.getPhone());
                ps.setString(4, user.getRole());
                ps.setString(5, user.getStatus());
                ps.setInt(6, user.getUserId());
                rows = ps.executeUpdate();
            }

            if (AppConstants.ROLE_CUSTOMER.equalsIgnoreCase(user.getRole())) {
                boolean hasCustomer = false;
                try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM customers WHERE user_id = ?")) {
                    ps.setInt(1, user.getUserId());
                    try (ResultSet rs = ps.executeQuery()) {
                        hasCustomer = rs.next();
                    }
                }
                if (!hasCustomer) {
                    createLinkedCustomer(conn, user.getUserId(), user.getFullName(), user.getPhone(), user.getEmail());
                } else {
                    String syncSql = "UPDATE customers SET full_name = ?, email = ?, phone = COALESCE(NULLIF(?, ''), phone) WHERE user_id = ?";
                    try (PreparedStatement ps = conn.prepareStatement(syncSql)) {
                        ps.setString(1, user.getFullName());
                        ps.setString(2, user.getEmail());
                        ps.setString(3, user.getPhone());
                        ps.setInt(4, user.getUserId());
                        ps.executeUpdate();
                    }
                }
            }

            conn.commit();
            return rows > 0;
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    public boolean updateStatus(int userId, String status) throws Exception {
        String sql = "UPDATE users SET status = ? WHERE user_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean resetPassword(int userId, String newPassword) throws Exception {
        String sql = "UPDATE users SET password = ? WHERE user_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isReferenced(int userId) throws Exception {
        String sql = "SELECT (" +
                     "  (SELECT COUNT(*) FROM bookings WHERE handled_by = ?) + " +
                     "  (SELECT COUNT(*) FROM stays WHERE checked_in_by = ? OR checked_out_by = ?) + " +
                     "  (SELECT COUNT(*) FROM room_upgrades WHERE handled_by = ?) + " +
                     "  (SELECT COUNT(*) FROM stay_services WHERE recorded_by = ?) + " +
                     "  (SELECT COUNT(*) FROM invoices WHERE created_by = ?) + " +
                     "  (SELECT COUNT(*) FROM payments WHERE confirmed_by = ?) + " +
                     "  (SELECT COUNT(*) FROM room_maintenance_logs WHERE reported_by = ? OR assigned_to = ?) + " +
                     "  (SELECT COUNT(*) FROM reviews WHERE replied_by = ?) + " +
                     "  (SELECT COUNT(*) FROM bookings b JOIN customers c ON b.customer_id = c.customer_id WHERE c.user_id = ?) + " +
                     "  (SELECT COUNT(*) FROM stays s JOIN customers c ON s.customer_id = c.customer_id WHERE c.user_id = ?) + " +
                     "  (SELECT COUNT(*) FROM invoices i JOIN customers c ON i.customer_id = c.customer_id WHERE c.user_id = ?) + " +
                     "  (SELECT COUNT(*) FROM payments p JOIN customers c ON p.customer_id = c.customer_id WHERE c.user_id = ?) + " +
                     "  (SELECT COUNT(*) FROM reviews r JOIN customers c ON r.customer_id = c.customer_id WHERE c.user_id = ?) + " +
                     "  (SELECT COUNT(*) FROM loyalty_transactions lt JOIN customers c ON lt.customer_id = c.customer_id WHERE c.user_id = ?)" +
                     ") AS ref_count";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 16; i++) {
                ps.setInt(i, userId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt("ref_count") > 0;
            }
        }
    }

    public boolean deleteIfUnused(int userId) throws Exception {
        if (isReferenced(userId)) {
            return false;
        }
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM customers WHERE user_id = ?")) {
                ps.setInt(1, userId);
                ps.executeUpdate();
            }
            int deleted;
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
                ps.setInt(1, userId);
                deleted = ps.executeUpdate();
            }

            conn.commit();
            return deleted > 0;
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private User mapRow(ResultSet rs) throws Exception {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setRole(rs.getString("role"));
        u.setStatus(rs.getString("status"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        u.setUpdatedAt(rs.getTimestamp("updated_at"));
        return u;
    }
}
