package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import model.Invoice;
import model.Stay;
import utils.AppConstants;
import utils.DBUtils;

/**
 * DAO quan ly hoa don (bang invoices).
 */
public class InvoiceDAO {

    private final LoyaltyDAO loyaltyDAO = new LoyaltyDAO();

    private Invoice mapRow(ResultSet rs) throws Exception {
        Invoice inv = new Invoice();
        inv.setInvoiceId(rs.getInt("invoice_id"));
        inv.setInvoiceCode(rs.getString("invoice_code"));
        int stayId = rs.getInt("stay_id");
        inv.setStayId(rs.wasNull() ? null : stayId);
        int bookingId = rs.getInt("booking_id");
        inv.setBookingId(rs.wasNull() ? null : bookingId);
        inv.setCustomerId(rs.getInt("customer_id"));
        inv.setRoomCharge(rs.getDouble("room_charge"));
        inv.setServiceCharge(rs.getDouble("service_charge"));
        inv.setUpgradeCharge(rs.getDouble("upgrade_charge"));
        inv.setSurcharge(rs.getDouble("surcharge"));
        inv.setTierDiscountAmount(rs.getDouble("tier_discount_amount"));
        inv.setPointsUsed(rs.getInt("points_used"));
        inv.setPointsDiscountAmount(rs.getDouble("points_discount_amount"));
        inv.setDepositDeducted(rs.getDouble("deposit_deducted"));
        inv.setPreviousPaidAmount(rs.getDouble("previous_paid_amount"));
        inv.setTotalAmount(rs.getDouble("total_amount"));
        inv.setFinalPayable(rs.getDouble("final_payable"));
        inv.setPaidAmount(rs.getDouble("paid_amount"));
        inv.setPaymentStatus(rs.getString("payment_status"));
        inv.setIssuedAt(rs.getTimestamp("issued_at"));
        int createdBy = rs.getInt("created_by");
        inv.setCreatedBy(rs.wasNull() ? null : createdBy);
        inv.setNotes(rs.getString("notes"));
        inv.setCustomerName(rs.getString("customer_name"));
        inv.setRoomNumber(rs.getString("room_number"));
        return inv;
    }

    public Invoice findByStayId(int stayId) throws Exception {
        try (Connection conn = DBUtils.getConnection()) {
            return findByStayId(conn, stayId);
        }
    }

    public Invoice findByStayId(Connection conn, int stayId) throws Exception {
        String sql = "SELECT i.*, c.full_name AS customer_name, r.room_number "
                + "FROM invoices i "
                + "JOIN customers c ON i.customer_id = c.customer_id "
                + "LEFT JOIN stays s ON i.stay_id = s.stay_id "
                + "LEFT JOIN rooms r ON s.room_id = r.room_id "
                + "WHERE i.stay_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stayId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Invoice findById(int invoiceId) throws Exception {
        String sql = "SELECT i.*, c.full_name AS customer_name, r.room_number "
                + "FROM invoices i "
                + "JOIN customers c ON i.customer_id = c.customer_id "
                + "LEFT JOIN stays s ON i.stay_id = s.stay_id "
                + "LEFT JOIN rooms r ON s.room_id = r.room_id "
                + "WHERE i.invoice_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Invoice> findByCustomerId(int customerId) throws Exception {
        return findByCustomerId(customerId, null, null, null, null);
    }

    public List<Invoice> findByCustomerId(int customerId, String keyword, String paymentStatus,
                                          Date dateFrom, Date dateTo) throws Exception {
        List<Invoice> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT i.*, c.full_name AS customer_name, r.room_number "
                + "FROM invoices i "
                + "JOIN customers c ON i.customer_id = c.customer_id "
                + "LEFT JOIN stays s ON i.stay_id = s.stay_id "
                + "LEFT JOIN rooms r ON s.room_id = r.room_id "
                + "WHERE i.customer_id = ? "
        );
        List<Object> params = new ArrayList<>();
        params.add(customerId);
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = "%" + keyword.trim() + "%";
            sql.append(" AND (i.invoice_code LIKE ? OR COALESCE(r.room_number, '') LIKE ? "
                    + "OR EXISTS (SELECT 1 FROM payments p WHERE p.invoice_id = i.invoice_id "
                    + "AND (p.payment_code LIKE ? OR COALESCE(p.reference_code, '') LIKE ?))) ");
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (paymentStatus != null && !paymentStatus.trim().isEmpty()) {
            sql.append(" AND i.payment_status = ? ");
            params.add(paymentStatus.trim());
        }
        if (dateFrom != null) {
            sql.append(" AND DATE(i.issued_at) >= ? ");
            params.add(dateFrom);
        }
        if (dateTo != null) {
            sql.append(" AND DATE(i.issued_at) <= ? ");
            params.add(dateTo);
        }
        sql.append(" ORDER BY i.invoice_id DESC");

        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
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

    public int createForStay(Stay stay, double surcharge, Integer staffUserId, String notes) throws Exception {
        return createForStay(stay, surcharge, 0, staffUserId, notes);
    }

    public int createForStay(Stay stay, double surcharge, int pointsToRedeem, Integer staffUserId, String notes) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);
            int invId = createForStay(conn, stay, surcharge, pointsToRedeem, staffUserId, notes);
            conn.commit();
            return invId;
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

    /**
     * Lap hoa don khi tra phong trong cung transaction:
     * - Tinh so dem thuc te (actual_check_in -> actual_check_out, toi thieu 1 dem)
     * - Cong dich vu phat sinh, chenh lech nang cap, phu thu (>= 0)
     * - Ap dung giam gia hang thanh vien truoc, sau do doi diem (toi da 10% tien phong)
     * - Tru tien coc da dong
     * - Neu final_payable == 0 (Paid ngay), tich diem & cap nhat chi tieu nam
     */
    public int createForStay(Connection conn, Stay stay, double surcharge, int pointsToRedeem,
                             Integer staffUserId, String notes) throws Exception {
        if (surcharge < 0) {
            throw new IllegalArgumentException("Phụ phí không được âm.");
        }
        Invoice existing = findByStayId(conn, stay.getStayId());
        if (existing != null) {
            return existing.getInvoiceId();
        }

        Timestamp actualCheckIn = stay.getActualCheckIn();
        Timestamp actualCheckOut = stay.getActualCheckOut();
        double nightlyRate = stay.getNightlyRate();
        int customerId = stay.getCustomerId();
        Integer bookingId = stay.getBookingId();

        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT actual_check_in, actual_check_out, nightly_rate, customer_id, booking_id FROM stays WHERE stay_id = ?")) {
            ps.setInt(1, stay.getStayId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    actualCheckIn = rs.getTimestamp("actual_check_in");
                    actualCheckOut = rs.getTimestamp("actual_check_out");
                    nightlyRate = rs.getDouble("nightly_rate");
                    customerId = rs.getInt("customer_id");
                    int bId = rs.getInt("booking_id");
                    bookingId = rs.wasNull() ? null : bId;
                }
            }
        }

        long nights = 1;
        if (actualCheckIn != null) {
            LocalDate inDate = actualCheckIn.toLocalDateTime().toLocalDate();
            LocalDate outDate = actualCheckOut != null
                    ? actualCheckOut.toLocalDateTime().toLocalDate()
                    : LocalDate.now();
            long diff = ChronoUnit.DAYS.between(inDate, outDate);
            if (diff > 1) {
                nights = diff;
            }
        }

        double roomCharge = nights * nightlyRate;
        double serviceCharge = 0.0;
        double upgradeCharge = 0.0;

        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COALESCE(SUM(total_price), 0) FROM stay_services WHERE stay_id = ?")) {
            ps.setInt(1, stay.getStayId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    serviceCharge = rs.getDouble(1);
                }
            }
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COALESCE(SUM(price_difference), 0) FROM room_upgrades WHERE stay_id = ?")) {
            ps.setInt(1, stay.getStayId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    upgradeCharge = rs.getDouble(1);
                }
            }
        }

        double grossTotal = Math.max(0.0, roomCharge + serviceCharge + upgradeCharge + surcharge);

        // Chuan hoa nam tai chinh & lay hang hien tai cua khach hang
        loyaltyDAO.syncAnnualSpendingYearIfNeeded(conn, customerId);
        String loyaltyTier = AppConstants.TIER_MEMBER;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT loyalty_tier FROM customers WHERE customer_id = ?")) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    loyaltyTier = rs.getString("loyalty_tier");
                }
            }
        }

        double tierRate = loyaltyDAO.getTierDiscountRate(conn, loyaltyTier);
        double eligibleForTier = Math.max(0.0, roomCharge + serviceCharge + upgradeCharge);
        double tierDiscountAmount = Math.min(grossTotal, Math.round(eligibleForTier * tierRate));
        double afterTier = Math.max(0.0, grossTotal - tierDiscountAmount);

        LoyaltyDAO.RedeemPreview redeemPreview = loyaltyDAO.previewPointRedemption(
                conn, customerId, pointsToRedeem, roomCharge, afterTier);
        int pointsUsed = redeemPreview.pointsUsed;
        double pointsDiscountAmount = redeemPreview.discountAmount;

        double totalAmount = Math.max(0.0, afterTier - pointsDiscountAmount);

        double depositDeducted = 0.0;
        if (bookingId != null) {
            double paidDeposit = 0.0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT paid_deposit FROM bookings WHERE booking_id = ?")) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        paidDeposit = rs.getDouble("paid_deposit");
                    }
                }
            }
            double alreadyDeducted = 0.0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COALESCE(SUM(deposit_deducted), 0) FROM invoices WHERE booking_id = ?")) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        alreadyDeducted = rs.getDouble(1);
                    }
                }
            }
            depositDeducted = Math.max(0.0, paidDeposit - alreadyDeducted);
        }

        depositDeducted = Math.min(totalAmount, depositDeducted);
        double previousPaidAmount = 0.0;
        double finalPayable = Math.max(0.0, totalAmount - depositDeducted - previousPaidAmount);
        String paymentStatus = (finalPayable <= 0.01)
                ? AppConstants.PAYMENT_STATUS_PAID
                : AppConstants.PAYMENT_STATUS_UNPAID;
        String invoiceCode = generateUniqueInvoiceCode(conn);

        String sql = "INSERT INTO invoices (invoice_code, stay_id, booking_id, customer_id, "
                + "room_charge, service_charge, upgrade_charge, surcharge, "
                + "tier_discount_amount, points_used, points_discount_amount, "
                + "deposit_deducted, previous_paid_amount, total_amount, final_payable, "
                + "paid_amount, payment_status, created_by, notes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?, ?)";
        int invoiceId = 0;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, invoiceCode);
            ps.setInt(2, stay.getStayId());
            if (bookingId != null) {
                ps.setInt(3, bookingId);
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setInt(4, customerId);
            ps.setDouble(5, roomCharge);
            ps.setDouble(6, serviceCharge);
            ps.setDouble(7, upgradeCharge);
            ps.setDouble(8, surcharge);
            ps.setDouble(9, tierDiscountAmount);
            ps.setInt(10, pointsUsed);
            ps.setDouble(11, pointsDiscountAmount);
            ps.setDouble(12, depositDeducted);
            ps.setDouble(13, previousPaidAmount);
            ps.setDouble(14, totalAmount);
            ps.setDouble(15, finalPayable);
            ps.setString(16, paymentStatus);
            if (staffUserId != null) {
                ps.setInt(17, staffUserId);
            } else {
                ps.setNull(17, Types.INTEGER);
            }
            ps.setString(18, notes);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    invoiceId = keys.getInt(1);
                }
            }
        }

        if (invoiceId <= 0) {
            throw new Exception("Không thể tạo hóa đơn cho phiếu thuê.");
        }

        if (pointsUsed > 0) {
            loyaltyDAO.applyPointRedemption(conn, customerId, invoiceId, pointsUsed, pointsDiscountAmount);
        }

        // Neu hoa don da duoc thanh toan du ngay khi xuat (coc >= tong tien), tich diem ngay
        if (AppConstants.PAYMENT_STATUS_PAID.equals(paymentStatus) && totalAmount > 0.0) {
            loyaltyDAO.earnPointsForPaidInvoice(conn, customerId, invoiceId, totalAmount);
        }

        return invoiceId;
    }

    private String generateUniqueInvoiceCode(Connection conn) throws Exception {
        for (int i = 0; i < 10; i++) {
            long suffix = (System.currentTimeMillis() % 1000000L) * 100 + ThreadLocalRandom.current().nextInt(100);
            String code = String.format("INV%08d", suffix % 100000000L);
            try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM invoices WHERE invoice_code = ?")) {
                ps.setString(1, code);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return code;
                    }
                }
            }
        }
        return "INV" + System.nanoTime() % 1000000000L;
    }
}
