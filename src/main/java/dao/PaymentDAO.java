package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import model.Payment;
import utils.AppConstants;
import utils.DBUtils;

/**
 * DAO quan ly giao dich thanh toan (bang payments) va cap nhat trang thai hoa don.
 */
public class PaymentDAO {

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
                    list.add(p);
                }
            }
        }
        return list;
    }

    /**
     * Ghi nhan thanh toan cho hoa don va cap nhat Unpaid / PartiallyPaid / Paid.
     */
    public boolean recordPayment(int invoiceId, double amount, String paymentMethod,
                                 String referenceCode, String notes, Integer staffUserId) throws Exception {
        if (amount <= 0) {
            throw new Exception("Số tiền thanh toán phải lớn hơn 0.");
        }

        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            conn.setAutoCommit(false);

            int customerId;
            Integer bookingId;
            double finalPayable;
            double currentPaid;

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT customer_id, booking_id, final_payable, paid_amount FROM invoices WHERE invoice_id = ? FOR UPDATE")) {
                ps.setInt(1, invoiceId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new Exception("Không tìm thấy hóa đơn.");
                    }
                    customerId = rs.getInt("customer_id");
                    int bId = rs.getInt("booking_id");
                    bookingId = rs.wasNull() ? null : bId;
                    finalPayable = rs.getDouble("final_payable");
                    currentPaid = rs.getDouble("paid_amount");
                }
            }

            String paymentCode = "PAY" + System.currentTimeMillis() % 100000000L;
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
                ps.setString(7, paymentMethod);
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

            double newPaid = currentPaid + amount;
            String newStatus;
            if (newPaid <= 0) {
                newStatus = AppConstants.PAYMENT_STATUS_UNPAID;
            } else if (newPaid + 0.01 < finalPayable) {
                newStatus = AppConstants.PAYMENT_STATUS_PARTIALLY_PAID;
            } else {
                newStatus = AppConstants.PAYMENT_STATUS_PAID;
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE invoices SET paid_amount = ?, payment_status = ? WHERE invoice_id = ?")) {
                ps.setDouble(1, newPaid);
                ps.setString(2, newStatus);
                ps.setInt(3, invoiceId);
                ps.executeUpdate();
            }

            conn.commit();

            if (AppConstants.PAYMENT_STATUS_PAID.equals(newStatus)) {
                new LoyaltyDAO().earnPointsForPaidInvoice(customerId, invoiceId, finalPayable);
            }
            return true;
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
