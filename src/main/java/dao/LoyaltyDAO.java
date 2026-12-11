package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import model.Customer;
import model.LoyaltyTransaction;
import utils.AppConstants;
import utils.DBUtils;

/**
 * DAO quan ly chuong trinh Khach hang than thiet (3.9):
 * hang thanh vien (Member/Silver/Gold/Platinum), tich diem, doi diem, lich su giao dich.
 */
public class LoyaltyDAO {

    public Customer findCustomerLoyalty(int customerId) throws Exception {
        String sql = "SELECT customer_id, full_name, phone, email, loyalty_tier, next_year_tier, "
                + "loyalty_points, annual_spending FROM customers WHERE customer_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Customer c = new Customer();
                    c.setCustomerId(rs.getInt("customer_id"));
                    c.setFullName(rs.getString("full_name"));
                    c.setPhone(rs.getString("phone"));
                    c.setEmail(rs.getString("email"));
                    c.setLoyaltyTier(rs.getString("loyalty_tier"));
                    c.setNextYearTier(rs.getString("next_year_tier"));
                    c.setLoyaltyPoints(rs.getInt("loyalty_points"));
                    c.setAnnualSpending(rs.getDouble("annual_spending"));
                    return c;
                }
            }
        }
        return null;
    }

    public List<LoyaltyTransaction> findTransactionsByCustomerId(int customerId) throws Exception {
        List<LoyaltyTransaction> list = new ArrayList<>();
        String sql = "SELECT * FROM loyalty_transactions WHERE customer_id = ? ORDER BY transaction_id DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LoyaltyTransaction tx = new LoyaltyTransaction();
                    tx.setTransactionId(rs.getInt("transaction_id"));
                    tx.setCustomerId(rs.getInt("customer_id"));
                    int invId = rs.getInt("invoice_id");
                    tx.setInvoiceId(rs.wasNull() ? null : invId);
                    tx.setTransactionType(rs.getString("transaction_type"));
                    tx.setPointsChange(rs.getInt("points_change"));
                    tx.setDescription(rs.getString("description"));
                    tx.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(tx);
                }
            }
        }
        return list;
    }

    public static double getTierDiscountRate(String tier) {
        if (AppConstants.TIER_SILVER.equalsIgnoreCase(tier)) return 0.05;
        if (AppConstants.TIER_GOLD.equalsIgnoreCase(tier)) return 0.10;
        if (AppConstants.TIER_PLATINUM.equalsIgnoreCase(tier)) return 0.15;
        return 0.0;
    }

    public static String calculateNextYearTier(double annualSpending) {
        if (annualSpending >= 50000000.0) return AppConstants.TIER_PLATINUM;
        if (annualSpending >= 20000000.0) return AppConstants.TIER_GOLD;
        if (annualSpending >= 5000000.0) return AppConstants.TIER_SILVER;
        return AppConstants.TIER_MEMBER;
    }

    /**
     * Tich diem sau khi hoa don thanh toan du (1 diem / 10.000d thuc chi)
     * va cap nhat annual_spending, next_year_tier.
     */
    public void earnPointsForPaidInvoice(int customerId, int invoiceId, double paidAmount) throws Exception {
        int earnedPoints = (int) (paidAmount / AppConstants.DEFAULT_EARN_VND_PER_POINT);
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            double currentSpending = 0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT annual_spending FROM customers WHERE customer_id = ? FOR UPDATE")) {
                ps.setInt(1, customerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        currentSpending = rs.getDouble("annual_spending");
                    }
                }
            }

            double newSpending = currentSpending + paidAmount;
            String nextTier = calculateNextYearTier(newSpending);

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE customers SET loyalty_points = loyalty_points + ?, annual_spending = ?, next_year_tier = ? WHERE customer_id = ?")) {
                ps.setInt(1, earnedPoints);
                ps.setDouble(2, newSpending);
                ps.setString(3, nextTier);
                ps.setInt(4, customerId);
                ps.executeUpdate();
            }

            if (earnedPoints > 0) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO loyalty_transactions (customer_id, invoice_id, transaction_type, points_change, description) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setInt(1, customerId);
                    ps.setInt(2, invoiceId);
                    ps.setString(3, AppConstants.LOYALTY_EARN);
                    ps.setInt(4, earnedPoints);
                    ps.setString(5, "Tích điểm từ hóa đơn #" + invoiceId);
                    ps.executeUpdate();
                }
            }

            conn.commit();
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
}
