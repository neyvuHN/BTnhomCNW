package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import model.Payment;
import utils.AppConstants;
import utils.DBUtils;

/**
 * DAO quan ly giao dich thanh toan & hoan tien hoa don (bang payments)
 * va cap nhat trang thai hoa don + tich diem thanh vien khi thanh toan du.
 */
public class PaymentDAO {

    private static final Set<String> VALID_PAYMENT_METHODS = new HashSet<>(Arrays.asList(
            "Cash", "BankTransfer", "Card", "EWallet"
    ));

    private final NotificationDAO notificationDAO = new NotificationDAO();

    public List<Payment> findByInvoiceId(int invoiceId) throws Exception {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT p.*, c.full_name AS customer_name "
                + "FROM payments p "
                + "JOIN customers c ON p.customer_id = c.customer_id "
                + "WHERE p.invoice_id = ? "
                + "ORDER BY p.payment_id DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Map<Integer, List<Payment>> findInvoicePaymentsGroupedByInvoiceId() throws Exception {
        Map<Integer, List<Payment>> map = new HashMap<>();
        String sql = "SELECT p.*, c.full_name AS customer_name "
                + "FROM payments p "
                + "JOIN customers c ON p.customer_id = c.customer_id "
                + "WHERE p.invoice_id IS NOT NULL "
                + "ORDER BY p.payment_id DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Payment p = mapRow(rs);
                if (p.getInvoiceId() != null) {
                    map.computeIfAbsent(p.getInvoiceId(), k -> new ArrayList<>()).add(p);
                }
            }
        }
        return map;
    }

    public List<Payment> findByCustomerId(int customerId) throws Exception {
        return findByCustomerId(customerId, null, null, null, null);
    }

    public List<Payment> findByCustomerId(int customerId, String keyword, String txType,
                                          Date dateFrom, Date dateTo) throws Exception {
        List<Payment> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT p.*, c.full_name AS customer_name "
                + "FROM payments p "
                + "JOIN customers c ON p.customer_id = c.customer_id "
                + "LEFT JOIN invoices i ON p.invoice_id = i.invoice_id "
                + "LEFT JOIN bookings b ON p.booking_id = b.booking_id "
                + "WHERE p.customer_id = ? "
        );
        List<Object> params = new ArrayList<>();
        params.add(customerId);
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = "%" + keyword.trim() + "%";
            sql.append(" AND (p.payment_code LIKE ? OR COALESCE(p.reference_code, '') LIKE ? "
                    + "OR COALESCE(p.notes, '') LIKE ? OR COALESCE(i.invoice_code, '') LIKE ? "
                    + "OR COALESCE(b.booking_code, '') LIKE ?) ");
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (txType != null && !txType.trim().isEmpty()) {
            sql.append(" AND p.transaction_type = ? ");
            params.add(txType.trim());
        }
        if (dateFrom != null) {
            sql.append(" AND DATE(p.payment_time) >= ? ");
            params.add(dateFrom);
        }
        if (dateTo != null) {
            sql.append(" AND DATE(p.payment_time) <= ? ");
            params.add(dateTo);
        }
        sql.append(" ORDER BY p.payment_id DESC");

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

    /**
     * Ghi nhan thanh toan cho hoa don:
     * - Chan thu tien neu hoa don da Paid/Refunded hoac vuot qua so du con phai tra
     * - Kiem tra phuong thuc thanh toan hop le
     * - Khi thanh toan du (Paid), tich diem & cap nhat annual_spending theo chi tieu thuc te (totalAmount)
     */
    public boolean recordPayment(int invoiceId, double amount, String paymentMethod,
                                 String referenceCode, String notes, Integer staffUserId) throws Exception {
        if (amount <= 0) {
            throw new IllegalArgumentException("Số tiền thanh toán phải lớn hơn 0.");
        }
        if (paymentMethod == null || !VALID_PAYMENT_METHODS.contains(paymentMethod.trim())) {
            throw new IllegalArgumentException("Phương thức thanh toán không hợp lệ.");
        }
        String safeMethod = paymentMethod.trim();

        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            int customerId;
            Integer bookingId;
            double totalAmount;
            double finalPayable;
            double currentPaid;
            String currentStatus;
            String invoiceCode;

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT invoice_code, customer_id, booking_id, total_amount, final_payable, paid_amount, payment_status "
                    + "FROM invoices WHERE invoice_id = ? FOR UPDATE")) {
                ps.setInt(1, invoiceId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Không tìm thấy hóa đơn.");
                    }
                    invoiceCode = rs.getString("invoice_code");
                    customerId = rs.getInt("customer_id");
                    int bId = rs.getInt("booking_id");
                    bookingId = rs.wasNull() ? null : bId;
                    totalAmount = rs.getDouble("total_amount");
                    finalPayable = rs.getDouble("final_payable");
                    currentPaid = rs.getDouble("paid_amount");
                    currentStatus = rs.getString("payment_status");
                }
            }

            if (AppConstants.PAYMENT_STATUS_PAID.equals(currentStatus)) {
                throw new IllegalStateException("Hóa đơn " + invoiceCode + " đã được thanh toán đầy đủ.");
            }
            if (AppConstants.PAYMENT_STATUS_REFUNDED.equals(currentStatus)) {
                throw new IllegalStateException("Hóa đơn " + invoiceCode + " đang ở trạng thái đã hoàn tiền.");
            }

            double remaining = Math.max(0.0, finalPayable - currentPaid);
            if (amount > remaining + 0.01) {
                throw new IllegalArgumentException("Số tiền thanh toán (" + formatVnd(amount)
                        + ") vượt quá số dư còn phải trả (" + formatVnd(remaining) + ").");
            }

            String paymentCode = generateUniquePaymentCode(conn, "PAY");
            String insertSql = "INSERT INTO payments (payment_code, booking_id, invoice_id, customer_id, "
                    + "transaction_type, amount, payment_method, status, reference_code, notes, confirmed_by) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, paymentCode);
                if (bookingId != null) {
                    ps.setInt(2, bookingId);
                } else {
                    ps.setNull(2, Types.INTEGER);
                }
                ps.setInt(3, invoiceId);
                ps.setInt(4, customerId);
                ps.setString(5, AppConstants.TX_PAYMENT);
                ps.setDouble(6, amount);
                ps.setString(7, safeMethod);
                ps.setString(8, AppConstants.TX_STATUS_COMPLETED);
                ps.setString(9, referenceCode);
                ps.setString(10, notes);
                if (staffUserId != null) {
                    ps.setInt(11, staffUserId);
                } else {
                    ps.setNull(11, Types.INTEGER);
                }
                ps.executeUpdate();
            }

            double newPaid = Math.min(finalPayable, currentPaid + amount);
            String newStatus;
            if (newPaid <= 0.0) {
                newStatus = AppConstants.PAYMENT_STATUS_UNPAID;
            } else if (newPaid + 0.01 < finalPayable) {
                newStatus = AppConstants.PAYMENT_STATUS_PARTIALLY_PAID;
            } else {
                newStatus = AppConstants.PAYMENT_STATUS_PAID;
                newPaid = finalPayable;
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE invoices SET paid_amount = ?, payment_status = ? WHERE invoice_id = ?")) {
                ps.setDouble(1, newPaid);
                ps.setString(2, newStatus);
                ps.setInt(3, invoiceId);
                ps.executeUpdate();
            }

            if (AppConstants.PAYMENT_STATUS_PAID.equals(oldStatus) && !AppConstants.PAYMENT_STATUS_PAID.equals(newStatus)) {
                new LoyaltyDAO().adjustPointsOnInvoiceRefund(conn, customerId, invoiceId, totalAmount);
            }

            if (AppConstants.PAYMENT_STATUS_PAID.equals(newStatus)) {
                // Chi tieu thuc te du dieu kien = total_amount (gom coc + da thu them, da tru uu dai & diem)
                new LoyaltyDAO().earnPointsForPaidInvoice(conn, customerId, invoiceId, totalAmount);
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Dieu chinh / hoan tien cho hoa don da thu tien (Muc 3.8 - trang thai Refunded & giao dich Refund).
     */
    public boolean refundInvoicePayment(int invoiceId, double amount, String paymentMethod,
                                        String referenceCode, String notes, Integer staffUserId) throws Exception {
        if (amount <= 0) {
            throw new IllegalArgumentException("Số tiền hoàn phải lớn hơn 0.");
        }
        if (paymentMethod == null || !VALID_PAYMENT_METHODS.contains(paymentMethod.trim())) {
            throw new IllegalArgumentException("Phương thức hoàn tiền không hợp lệ.");
        }
        String safeMethod = paymentMethod.trim();

        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            int customerId;
            Integer bookingId;
            double currentPaid;
            double totalAmount;
            String oldStatus;
            String invoiceCode;

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT invoice_code, customer_id, booking_id, paid_amount, total_amount, payment_status FROM invoices WHERE invoice_id = ? FOR UPDATE")) {
                ps.setInt(1, invoiceId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Không tìm thấy hóa đơn.");
                    }
                    invoiceCode = rs.getString("invoice_code");
                    customerId = rs.getInt("customer_id");
                    int bId = rs.getInt("booking_id");
                    bookingId = rs.wasNull() ? null : bId;
                    currentPaid = rs.getDouble("paid_amount");
                    totalAmount = rs.getDouble("total_amount");
                    oldStatus = rs.getString("payment_status");
                }
            }

            if (currentPaid <= 0.01) {
                throw new IllegalStateException("Hóa đơn " + invoiceCode + " chưa có khoản thanh toán thêm nào để hoàn tiền.");
            }
            if (amount > currentPaid + 0.01) {
                throw new IllegalArgumentException("Số tiền hoàn (" + formatVnd(amount)
                        + ") vượt quá số tiền đã thanh toán trên hóa đơn (" + formatVnd(currentPaid) + ").");
            }

            String paymentCode = generateUniquePaymentCode(conn, "REF");
            String safeNotes = (notes != null && !notes.trim().isEmpty())
                    ? notes.trim()
                    : ("Hoàn tiền điều chỉnh cho hóa đơn " + invoiceCode);

            String insertSql = "INSERT INTO payments (payment_code, booking_id, invoice_id, customer_id, "
                    + "transaction_type, amount, payment_method, status, reference_code, notes, confirmed_by) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, paymentCode);
                if (bookingId != null) {
                    ps.setInt(2, bookingId);
                } else {
                    ps.setNull(2, Types.INTEGER);
                }
                ps.setInt(3, invoiceId);
                ps.setInt(4, customerId);
                ps.setString(5, AppConstants.TX_REFUND);
                ps.setDouble(6, amount);
                ps.setString(7, safeMethod);
                ps.setString(8, AppConstants.TX_STATUS_COMPLETED);
                ps.setString(9, referenceCode);
                ps.setString(10, safeNotes);
                if (staffUserId != null) {
                    ps.setInt(11, staffUserId);
                } else {
                    ps.setNull(11, Types.INTEGER);
                }
                ps.executeUpdate();
            }

            double newPaid = Math.max(0.0, currentPaid - amount);
            String newStatus = (newPaid <= 0.01)
                    ? AppConstants.PAYMENT_STATUS_REFUNDED
                    : AppConstants.PAYMENT_STATUS_PARTIALLY_PAID;
            if (newPaid <= 0.01) {
                newPaid = 0.0;
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE invoices SET paid_amount = ?, payment_status = ? WHERE invoice_id = ?")) {
                ps.setDouble(1, newPaid);
                ps.setString(2, newStatus);
                ps.setInt(3, invoiceId);
                ps.executeUpdate();
            }

            if (AppConstants.PAYMENT_STATUS_PAID.equals(oldStatus) && !AppConstants.PAYMENT_STATUS_PAID.equals(newStatus)) {
                new LoyaltyDAO().adjustPointsOnInvoiceRefund(conn, customerId, invoiceId, totalAmount);
            }

            notificationDAO.createForCustomer(
                    conn,
                    customerId,
                    AppConstants.NOTIF_SYSTEM,
                    "Hoàn tiền hóa đơn " + invoiceCode,
                    "Giao dịch hoàn tiền " + paymentCode + " số tiền " + formatVnd(amount)
                            + " cho hóa đơn " + invoiceCode + " đã được thực hiện. " + safeNotes,
                    bookingId
            );

            conn.commit();
            return true;
        } catch (Exception e) {
            DBUtils.rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    private Payment mapRow(ResultSet rs) throws Exception {
        Payment p = new Payment();
        p.setPaymentId(rs.getInt("payment_id"));
        p.setPaymentCode(rs.getString("payment_code"));
        int bookingId = rs.getInt("booking_id");
        p.setBookingId(rs.wasNull() ? null : bookingId);
        int invId = rs.getInt("invoice_id");
        p.setInvoiceId(rs.wasNull() ? null : invId);
        p.setCustomerId(rs.getInt("customer_id"));
        p.setTransactionType(rs.getString("transaction_type"));
        p.setAmount(rs.getDouble("amount"));
        p.setPaymentMethod(rs.getString("payment_method"));
        p.setPaymentTime(rs.getTimestamp("payment_time"));
        p.setStatus(rs.getString("status"));
        p.setReferenceCode(rs.getString("reference_code"));
        p.setNotes(rs.getString("notes"));
        int confirmedBy = rs.getInt("confirmed_by");
        p.setConfirmedBy(rs.wasNull() ? null : confirmedBy);
        p.setCustomerName(rs.getString("customer_name"));
        return p;
    }

    private String generateUniquePaymentCode(Connection conn, String prefix) throws Exception {
        for (int i = 0; i < 10; i++) {
            long suffix = (System.currentTimeMillis() % 1000000L) * 100 + ThreadLocalRandom.current().nextInt(100);
            String code = String.format("%s%08d", prefix, suffix % 100000000L);
            try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM payments WHERE payment_code = ?")) {
                ps.setString(1, code);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return code;
                    }
                }
            }
        }
        return prefix + (System.nanoTime() % 1000000000L);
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
