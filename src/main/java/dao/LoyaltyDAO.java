package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import model.Customer;
import model.LoyaltyTransaction;
import utils.AppConstants;
import utils.DBUtils;

/**
 * DAO quan ly chuong trinh Khach hang than thiet (3.9):
 * hang thanh vien (Member/Silver/Gold/Platinum), tich diem, doi diem, lich su giao dich,
 * doc cau hinh dong tu system_policies va xet hang theo nam duong lich.
 */
public class LoyaltyDAO {

    public static class LoyaltyPolicy {
        public final int earnVndPerPoint;
        public final int redeemPoints;
        public final double redeemVnd;
        public final double maxRoomDiscountRate;
        public final double silverMinSpending;
        public final double silverDiscountRate;
        public final double goldMinSpending;
        public final double goldDiscountRate;
        public final double platinumMinSpending;
        public final double platinumDiscountRate;

        public LoyaltyPolicy(int earnVndPerPoint, int redeemPoints, double redeemVnd, double maxRoomDiscountRate,
                             double silverMinSpending, double silverDiscountRate,
                             double goldMinSpending, double goldDiscountRate,
                             double platinumMinSpending, double platinumDiscountRate) {
            this.earnVndPerPoint = earnVndPerPoint;
            this.redeemPoints = redeemPoints;
            this.redeemVnd = redeemVnd;
            this.maxRoomDiscountRate = maxRoomDiscountRate;
            this.silverMinSpending = silverMinSpending;
            this.silverDiscountRate = silverDiscountRate;
            this.goldMinSpending = goldMinSpending;
            this.goldDiscountRate = goldDiscountRate;
            this.platinumMinSpending = platinumMinSpending;
            this.platinumDiscountRate = platinumDiscountRate;
        }
    }

    public static class RedeemPreview {
        public final int pointsUsed;
        public final double discountAmount;

        public RedeemPreview(int pointsUsed, double discountAmount) {
            this.pointsUsed = pointsUsed;
            this.discountAmount = discountAmount;
        }
    }

    private final NotificationDAO notificationDAO = new NotificationDAO();

    public LoyaltyPolicy loadPolicy() throws Exception {
        try (Connection conn = DBUtils.getConnection()) {
            return loadPolicy(conn);
        }
    }

    public LoyaltyPolicy loadPolicy(Connection conn) {
        Map<String, String> map = new HashMap<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT policy_key, policy_value FROM system_policies");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("policy_key"), rs.getString("policy_value"));
            }
        } catch (Exception ignored) {
        }

        int earnVnd = Math.max(1, parseInt(map.get("loyalty_earn_vnd_per_point"), AppConstants.DEFAULT_EARN_VND_PER_POINT));
        int redeemPts = Math.max(1, parseInt(map.get("loyalty_redeem_points"), AppConstants.DEFAULT_REDEEM_POINTS));
        double redeemVnd = Math.max(0.0, parseDouble(map.get("loyalty_redeem_vnd"), AppConstants.DEFAULT_REDEEM_VND));
        double maxRoomRate = clampRate(parseDouble(map.get("loyalty_max_room_discount_rate"), AppConstants.DEFAULT_MAX_POINT_DISCOUNT_RATE));

        double silverMin = Math.max(0.0, parseDouble(map.get("tier_silver_min_spending"), 5000000.0));
        double silverRate = clampRate(parseDouble(map.get("tier_silver_discount_rate"), 0.05));
        double goldMin = Math.max(silverMin, parseDouble(map.get("tier_gold_min_spending"), 15000000.0));
        double goldRate = clampRate(parseDouble(map.get("tier_gold_discount_rate"), 0.07));
        double platinumMin = Math.max(goldMin, parseDouble(map.get("tier_platinum_min_spending"), 30000000.0));
        double platinumRate = clampRate(parseDouble(map.get("tier_platinum_discount_rate"), 0.10));

        return new LoyaltyPolicy(earnVnd, redeemPts, redeemVnd, maxRoomRate,
                silverMin, silverRate, goldMin, goldRate, platinumMin, platinumRate);
    }

    /**
     * Chuyen hang khi sang nam duong lich moi (hang dat trong nam truoc co hieu luc nam nay).
     */
    public void syncAnnualSpendingYearIfNeeded(Connection conn, int customerId) throws Exception {
        int currentYear = LocalDate.now().getYear();
        String sql = "SELECT loyalty_tier, next_year_tier, spending_year FROM customers WHERE customer_id = ? FOR UPDATE";
        int spendingYear = currentYear;
        String nextYearTier = AppConstants.TIER_MEMBER;
        boolean found = false;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    found = true;
                    spendingYear = rs.getInt("spending_year");
                    String ny = rs.getString("next_year_tier");
                    if (ny != null && !ny.trim().isEmpty()) {
                        nextYearTier = ny;
                    }
                }
            }
        }

        if (!found || spendingYear >= currentYear) {
            return;
        }

        String effectiveTier = (spendingYear == currentYear - 1) ? nextYearTier : AppConstants.TIER_MEMBER;
        String updSql = "UPDATE customers SET loyalty_tier = ?, next_year_tier = ?, annual_spending = 0.00, spending_year = ? "
                + "WHERE customer_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(updSql)) {
            ps.setString(1, effectiveTier);
            ps.setString(2, AppConstants.TIER_MEMBER);
            ps.setInt(3, currentYear);
            ps.setInt(4, customerId);
            ps.executeUpdate();
        }
    }

    public Customer findCustomerLoyalty(int customerId) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);
            syncAnnualSpendingYearIfNeeded(conn, customerId);
            conn.commit();

            String sql = "SELECT customer_id, full_name, phone, email, loyalty_tier, next_year_tier, "
                    + "loyalty_points, annual_spending, spending_year FROM customers WHERE customer_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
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
                        c.setSpendingYear(rs.getInt("spending_year"));
                        return c;
                    }
                }
            }
            return null;
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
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
        if (AppConstants.TIER_GOLD.equalsIgnoreCase(tier)) return 0.07;
        if (AppConstants.TIER_PLATINUM.equalsIgnoreCase(tier)) return 0.10;
        return 0.0;
    }

    public double getTierDiscountRate(Connection conn, String tier) {
        LoyaltyPolicy policy = loadPolicy(conn);
        if (AppConstants.TIER_SILVER.equalsIgnoreCase(tier)) return policy.silverDiscountRate;
        if (AppConstants.TIER_GOLD.equalsIgnoreCase(tier)) return policy.goldDiscountRate;
        if (AppConstants.TIER_PLATINUM.equalsIgnoreCase(tier)) return policy.platinumDiscountRate;
        return 0.0;
    }

    public static String calculateNextYearTier(double annualSpending) {
        if (annualSpending >= 30000000.0) return AppConstants.TIER_PLATINUM;
        if (annualSpending >= 15000000.0) return AppConstants.TIER_GOLD;
        if (annualSpending >= 5000000.0) return AppConstants.TIER_SILVER;
        return AppConstants.TIER_MEMBER;
    }

    public String calculateNextYearTier(LoyaltyPolicy policy, double annualSpending) {
        if (annualSpending >= policy.platinumMinSpending) return AppConstants.TIER_PLATINUM;
        if (annualSpending >= policy.goldMinSpending) return AppConstants.TIER_GOLD;
        if (annualSpending >= policy.silverMinSpending) return AppConstants.TIER_SILVER;
        return AppConstants.TIER_MEMBER;
    }

    /**
     * Kiem tra va tinh so tien giam tu diem doi (Muc 3.9: 100 diem = 10.000d, toi da 10% tien phong).
     */
    public RedeemPreview previewPointRedemption(Connection conn, int customerId, int requestedPoints,
                                                double roomCharge, double remainingAfterTierDiscount) throws Exception {
        if (requestedPoints < 0) {
            throw new IllegalArgumentException("Số điểm sử dụng không được âm.");
        }
        if (requestedPoints == 0) {
            return new RedeemPreview(0, 0.0);
        }

        LoyaltyPolicy policy = loadPolicy(conn);
        int availablePoints = 0;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT loyalty_points FROM customers WHERE customer_id = ? FOR UPDATE")) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Không tìm thấy hồ sơ khách hàng.");
                }
                availablePoints = rs.getInt("loyalty_points");
            }
        }

        if (requestedPoints > availablePoints) {
            throw new IllegalArgumentException("Số điểm sử dụng (" + requestedPoints
                    + ") vượt quá điểm hiện có (" + availablePoints + " điểm).");
        }

        double discount = Math.round(requestedPoints * (policy.redeemVnd / policy.redeemPoints));
        double maxByRoom = Math.floor(Math.max(0.0, roomCharge) * policy.maxRoomDiscountRate);
        double maxAllowed = Math.min(maxByRoom, Math.max(0.0, remainingAfterTierDiscount));

        if (discount > maxByRoom + 0.01) {
            int maxPts = (int) Math.floor(maxByRoom * policy.redeemPoints / Math.max(1.0, policy.redeemVnd));
            throw new IllegalArgumentException("Mức giảm từ điểm (" + formatVnd(discount)
                    + ") vượt quá giới hạn " + Math.round(policy.maxRoomDiscountRate * 100)
                    + "% tiền phòng (tối đa " + formatVnd(maxByRoom) + " / " + maxPts + " điểm).");
        }
        if (discount > maxAllowed + 0.01) {
            throw new IllegalArgumentException("Số tiền giảm từ điểm không được vượt quá phần tiền còn lại sau ưu đãi hạng ("
                    + formatVnd(maxAllowed) + ").");
        }

        return new RedeemPreview(requestedPoints, discount);
    }

    /**
     * Tru diem da quy doi va ghi loyalty_transactions + thong bao cho Customer.
     */
    public void applyPointRedemption(Connection conn, int customerId, int invoiceId,
                                     int pointsUsed, double discountAmount) throws Exception {
        if (pointsUsed <= 0) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE customers SET loyalty_points = GREATEST(0, loyalty_points - ?) WHERE customer_id = ?")) {
            ps.setInt(1, pointsUsed);
            ps.setInt(2, customerId);
            ps.executeUpdate();
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO loyalty_transactions (customer_id, invoice_id, transaction_type, points_change, description) "
                + "VALUES (?, ?, ?, ?, ?)")) {
            ps.setInt(1, customerId);
            ps.setInt(2, invoiceId);
            ps.setString(3, AppConstants.LOYALTY_REDEEM);
            ps.setInt(4, -pointsUsed);
            ps.setString(5, "Đổi " + pointsUsed + " điểm giảm " + formatVnd(discountAmount) + " cho hóa đơn #" + invoiceId);
            ps.executeUpdate();
        }

        notificationDAO.createForCustomer(
                conn,
                customerId,
                AppConstants.NOTIF_LOYALTY,
                "Đã sử dụng " + pointsUsed + " điểm thành viên",
                "Bạn đã đổi " + pointsUsed + " điểm để giảm " + formatVnd(discountAmount)
                        + " trên hóa đơn #" + invoiceId + ".",
                null
        );
    }

    /**
     * Tich diem sau khi hoa don thanh toan du (chi tieu thuc te du dieu kien, bao gom coc, tru phan da giam bang diem)
     * va cap nhat annual_spending, next_year_tier, gui thong bao Loyalty.
     */
    public void earnPointsForPaidInvoice(int customerId, int invoiceId, double eligiblePaidAmount) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);
            earnPointsForPaidInvoice(conn, customerId, invoiceId, eligiblePaidAmount);
            conn.commit();
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public void earnPointsForPaidInvoice(Connection conn, int customerId, int invoiceId, double eligiblePaidAmount) throws Exception {
        double safeAmount = Math.max(0.0, eligiblePaidAmount);
        if (safeAmount <= 0.0) {
            return;
        }

        // Chong tich diem trung lap neu hoa don dang co diem thuc linh > 0
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COALESCE(SUM(points_change), 0) FROM loyalty_transactions WHERE invoice_id = ? AND transaction_type IN (?, ?)")) {
            ps.setInt(1, invoiceId);
            ps.setString(2, AppConstants.LOYALTY_EARN);
            ps.setString(3, AppConstants.LOYALTY_ADJUST);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return;
                }
            }
        }

        syncAnnualSpendingYearIfNeeded(conn, customerId);
        LoyaltyPolicy policy = loadPolicy(conn);
        int earnedPoints = (int) Math.floor(safeAmount / policy.earnVndPerPoint);

        double currentSpending = 0.0;
        String oldNextTier = AppConstants.TIER_MEMBER;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT annual_spending, next_year_tier FROM customers WHERE customer_id = ? FOR UPDATE")) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return;
                }
                currentSpending = rs.getDouble("annual_spending");
                String ny = rs.getString("next_year_tier");
                if (ny != null && !ny.trim().isEmpty()) {
                    oldNextTier = ny;
                }
            }
        }

        double newSpending = currentSpending + safeAmount;
        String nextTier = calculateNextYearTier(policy, newSpending);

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
                ps.setString(5, "Tích điểm từ hóa đơn #" + invoiceId + " (chi tiêu thực tế " + formatVnd(safeAmount) + ")");
                ps.executeUpdate();
            }
        }

        boolean tierUpgraded = !nextTier.equalsIgnoreCase(oldNextTier);
        if (earnedPoints > 0 || tierUpgraded) {
            String title = tierUpgraded
                    ? ("Chúc mừng thăng hạng dự kiến " + nextTier + "!")
                    : ("Tích lũy +" + earnedPoints + " điểm thành viên");
            String content = "Hóa đơn #" + invoiceId + " đã hoàn tất thanh toán (" + formatVnd(safeAmount) + "). "
                    + "Bạn được cộng " + earnedPoints + " điểm. Tổng chi tiêu hợp lệ năm "
                    + LocalDate.now().getYear() + ": " + formatVnd(newSpending)
                    + (tierUpgraded ? (" — Đạt chuẩn hạng " + nextTier + " cho năm tiếp theo!") : ".");
            notificationDAO.createForCustomer(
                    conn, customerId, AppConstants.NOTIF_LOYALTY, title, content, null
            );
        }
    }

    public void adjustPointsOnInvoiceRefund(Connection conn, int customerId, int invoiceId, double eligibleTotalAmount) throws Exception {
        int netEarned = 0;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COALESCE(SUM(points_change), 0) FROM loyalty_transactions WHERE invoice_id = ? AND transaction_type IN (?, ?)")) {
            ps.setInt(1, invoiceId);
            ps.setString(2, AppConstants.LOYALTY_EARN);
            ps.setString(3, AppConstants.LOYALTY_ADJUST);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    netEarned = rs.getInt(1);
                }
            }
        }
        if (netEarned <= 0 && eligibleTotalAmount <= 0.01) {
            return;
        }

        syncAnnualSpendingYearIfNeeded(conn, customerId);
        LoyaltyPolicy policy = loadPolicy(conn);

        int currentPoints = 0;
        double currentSpending = 0.0;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT loyalty_points, annual_spending FROM customers WHERE customer_id = ? FOR UPDATE")) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return;
                }
                currentPoints = rs.getInt("loyalty_points");
                currentSpending = rs.getDouble("annual_spending");
            }
        }

        int pointsDeduct = Math.min(currentPoints, Math.max(0, netEarned));
        int newPoints = Math.max(0, currentPoints - pointsDeduct);
        double newSpending = Math.max(0.0, currentSpending - Math.max(0.0, eligibleTotalAmount));
        String nextTier = calculateNextYearTier(policy, newSpending);

        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE customers SET loyalty_points = ?, annual_spending = ?, next_year_tier = ? WHERE customer_id = ?")) {
            ps.setInt(1, newPoints);
            ps.setDouble(2, newSpending);
            ps.setString(3, nextTier);
            ps.setInt(4, customerId);
            ps.executeUpdate();
        }

        if (pointsDeduct > 0) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO loyalty_transactions (customer_id, invoice_id, transaction_type, points_change, description) VALUES (?, ?, ?, ?, ?)")) {
                ps.setInt(1, customerId);
                ps.setInt(2, invoiceId);
                ps.setString(3, AppConstants.LOYALTY_ADJUST);
                ps.setInt(4, -pointsDeduct);
                ps.setString(5, "Điều chỉnh trừ " + pointsDeduct + " điểm do hoàn tiền hóa đơn #" + invoiceId);
                ps.executeUpdate();
            }
        }
    }

    private int parseInt(String raw, int fallback) {
        try {
            return raw != null ? Integer.parseInt(raw.trim()) : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }

    private double parseDouble(String raw, double fallback) {
        try {
            return raw != null ? Double.parseDouble(raw.trim()) : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }

    private double clampRate(double val) {
        if (val < 0.0) return 0.0;
        if (val > 1.0) return 1.0;
        return val;
    }

    private String formatVnd(double amount) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        return nf.format(Math.round(amount)) + "₫";
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (Exception ignored) {
            }
        }
    }
}
