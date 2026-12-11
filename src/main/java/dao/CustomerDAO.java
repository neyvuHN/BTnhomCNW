package dao;

import model.Customer;
import utils.AppConstants;
import utils.DBUtils;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public Customer findByUserId(int userId) throws Exception {
        String sql = "SELECT customer_id, user_id, full_name, dob, gender, phone, email, address, id_number, "
                   + "loyalty_tier, next_year_tier, annual_spending, spending_year, loyalty_points, created_at, updated_at "
                   + "FROM customers WHERE user_id = ?";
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

    public Customer findById(int customerId) throws Exception {
        String sql = "SELECT customer_id, user_id, full_name, dob, gender, phone, email, address, id_number, "
                   + "loyalty_tier, next_year_tier, annual_spending, spending_year, loyalty_points, created_at, updated_at "
                   + "FROM customers WHERE customer_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Customer> findAll() throws Exception {
        return search(null, null);
    }

    public List<Customer> search(String keyword, String loyaltyTier) throws Exception {
        return search(keyword, loyaltyTier, null);
    }

    public List<Customer> search(String keyword, String loyaltyTier, Integer minPoints) throws Exception {
        List<Customer> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder(
                "SELECT customer_id, user_id, full_name, dob, gender, phone, email, address, id_number, " +
                "       loyalty_tier, next_year_tier, annual_spending, spending_year, loyalty_points, created_at, updated_at " +
                "FROM customers WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = "%" + keyword.trim() + "%";
            sb.append(" AND (CAST(customer_id AS CHAR) LIKE ? OR full_name LIKE ? OR phone LIKE ? OR email LIKE ? OR id_number LIKE ?) ");
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (loyaltyTier != null && !loyaltyTier.trim().isEmpty()) {
            sb.append(" AND loyalty_tier = ? ");
            params.add(loyaltyTier.trim());
        }
        if (minPoints != null && minPoints > 0) {
            sb.append(" AND loyalty_points >= ? ");
            params.add(minPoints);
        }
        sb.append(" ORDER BY created_at DESC, customer_id DESC");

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

    public boolean existsByIdNumber(String idNumber, Integer excludeCustomerId) throws Exception {
        if (idNumber == null || idNumber.trim().isEmpty()) {
            return false;
        }
        String sql = excludeCustomerId == null
                ? "SELECT COUNT(*) FROM customers WHERE id_number = ?"
                : "SELECT COUNT(*) FROM customers WHERE id_number = ? AND customer_id <> ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idNumber.trim());
            if (excludeCustomerId != null) {
                ps.setInt(2, excludeCustomerId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int insertWalkIn(Customer c) throws Exception {
        String sql = "INSERT INTO customers (user_id, full_name, dob, gender, phone, email, address, id_number, " +
                     "loyalty_tier, next_year_tier, annual_spending, spending_year, loyalty_points) " +
                     "VALUES (NULL, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0.00, ?, 0)";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getFullName());
            if (c.getDob() != null) {
                ps.setDate(2, c.getDob());
            } else {
                ps.setNull(2, java.sql.Types.DATE);
            }
            ps.setString(3, c.getGender());
            ps.setString(4, c.getPhone());
            ps.setString(5, c.getEmail());
            ps.setString(6, c.getAddress());
            ps.setString(7, c.getIdNumber());
            ps.setString(8, AppConstants.TIER_MEMBER);
            ps.setString(9, AppConstants.TIER_MEMBER);
            ps.setInt(10, LocalDate.now().getYear());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean update(Customer c) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            String sql = "UPDATE customers SET full_name = ?, dob = ?, gender = ?, phone = ?, email = ?, " +
                         "address = ?, id_number = ? WHERE customer_id = ?";
            int updated;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, c.getFullName());
                if (c.getDob() != null) {
                    ps.setDate(2, c.getDob());
                } else {
                    ps.setNull(2, java.sql.Types.DATE);
                }
                ps.setString(3, c.getGender());
                ps.setString(4, c.getPhone());
                ps.setString(5, c.getEmail());
                ps.setString(6, c.getAddress());
                ps.setString(7, c.getIdNumber());
                ps.setInt(8, c.getCustomerId());
                updated = ps.executeUpdate();
            }

            // Dong bo nguoc sang bang users neu khach hang co tai khoan lien ket
            Integer linkedUserId = null;
            try (PreparedStatement ps = conn.prepareStatement("SELECT user_id FROM customers WHERE customer_id = ?")) {
                ps.setInt(1, c.getCustomerId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int uid = rs.getInt("user_id");
                        if (!rs.wasNull()) {
                            linkedUserId = uid;
                        }
                    }
                }
            }
            if (linkedUserId != null) {
                String updUserSql = "UPDATE users SET full_name = ?, phone = ?, email = COALESCE(?, email) WHERE user_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(updUserSql)) {
                    ps.setString(1, c.getFullName());
                    ps.setString(2, c.getPhone());
                    ps.setString(3, c.getEmail());
                    ps.setInt(4, linkedUserId);
                    ps.executeUpdate();
                }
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

    public boolean updatePersonalDetailsByUser(int userId, Date dob, String gender, String address, String idNumber) throws Exception {
        String sql = "UPDATE customers SET dob = ?, gender = ?, address = ?, id_number = ? WHERE user_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (dob != null) {
                ps.setDate(1, dob);
            } else {
                ps.setNull(1, java.sql.Types.DATE);
            }
            ps.setString(2, gender);
            ps.setString(3, address);
            ps.setString(4, idNumber);
            ps.setInt(5, userId);
            return ps.executeUpdate() > 0;
        }
    }

    private Customer mapRow(ResultSet rs) throws Exception {
        Customer c = new Customer();
        c.setCustomerId(rs.getInt("customer_id"));
        int uid = rs.getInt("user_id");
        c.setUserId(rs.wasNull() ? null : uid);
        c.setFullName(rs.getString("full_name"));
        c.setDob(rs.getDate("dob"));
        c.setGender(rs.getString("gender"));
        c.setPhone(rs.getString("phone"));
        c.setEmail(rs.getString("email"));
        c.setAddress(rs.getString("address"));
        c.setIdNumber(rs.getString("id_number"));
        c.setLoyaltyTier(rs.getString("loyalty_tier"));
        c.setNextYearTier(rs.getString("next_year_tier"));
        c.setAnnualSpending(rs.getDouble("annual_spending"));
        c.setSpendingYear(rs.getInt("spending_year"));
        c.setLoyaltyPoints(rs.getInt("loyalty_points"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        c.setUpdatedAt(rs.getTimestamp("updated_at"));
        return c;
    }
}
