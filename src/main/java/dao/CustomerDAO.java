package dao;

import model.Customer;
import utils.DBUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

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
