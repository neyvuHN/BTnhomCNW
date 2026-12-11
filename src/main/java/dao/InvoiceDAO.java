package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import model.Invoice;
import model.Stay;
import utils.AppConstants;
import utils.DBUtils;

/**
 * DAO quan ly hoa don (bang invoices).
 */
public class InvoiceDAO {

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
        String sql = "SELECT i.*, c.full_name AS customer_name, r.room_number "
                + "FROM invoices i "
                + "JOIN customers c ON i.customer_id = c.customer_id "
                + "LEFT JOIN stays s ON i.stay_id = s.stay_id "
                + "LEFT JOIN rooms r ON s.room_id = r.room_id "
                + "WHERE i.stay_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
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
        List<Invoice> list = new ArrayList<>();
        String sql = "SELECT i.*, c.full_name AS customer_name, r.room_number "
                + "FROM invoices i "
                + "JOIN customers c ON i.customer_id = c.customer_id "
                + "LEFT JOIN stays s ON i.stay_id = s.stay_id "
                + "LEFT JOIN rooms r ON s.room_id = r.room_id "
                + "WHERE i.customer_id = ? "
                + "ORDER BY i.invoice_id DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Lap hoa don co ban khi tra phong.
     */
    public int createForStay(Stay stay, double surcharge, Integer staffUserId, String notes) throws Exception {
        Invoice existing = findByStayId(stay.getStayId());
        if (existing != null) {
            return existing.getInvoiceId();
        }

        long nights = 1;
        if (stay.getActualCheckIn() != null && stay.getExpectedCheckOut() != null) {
            long diff = ChronoUnit.DAYS.between(
                    stay.getActualCheckIn().toLocalDateTime().toLocalDate(),
                    stay.getExpectedCheckOut().toLocalDate());
            if (diff > 1) {
                nights = diff;
            }
        }

        double roomCharge = nights * stay.getNightlyRate();
        double serviceCharge = 0.0;
        double upgradeCharge = 0.0;

        try (Connection conn = DBUtils.getConnection()) {
            // Cong tong dich vu phat sinh neu da co trong stay_services
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COALESCE(SUM(total_price), 0) FROM stay_services WHERE stay_id = ?")) {
                ps.setInt(1, stay.getStayId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        serviceCharge = rs.getDouble(1);
                    }
                }
            }

            // Cong tong chenh lech nang cap phong neu co trong room_upgrades
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COALESCE(SUM(price_difference), 0) FROM room_upgrades WHERE stay_id = ?")) {
                ps.setInt(1, stay.getStayId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        upgradeCharge = rs.getDouble(1);
                    }
                }
            }

            double depositDeducted = 0.0;
            if (stay.getBookingId() != null) {
                double paidDeposit = 0.0;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT paid_deposit FROM bookings WHERE booking_id = ?")) {
                    ps.setInt(1, stay.getBookingId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            paidDeposit = rs.getDouble("paid_deposit");
                        }
                    }
                }
                double alreadyDeducted = 0.0;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT COALESCE(SUM(deposit_deducted), 0) FROM invoices WHERE booking_id = ?")) {
                    ps.setInt(1, stay.getBookingId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            alreadyDeducted = rs.getDouble(1);
                        }
                    }
                }
                depositDeducted = Math.max(0.0, paidDeposit - alreadyDeducted);
            }

            double totalAmount = roomCharge + serviceCharge + upgradeCharge + surcharge;
            depositDeducted = Math.min(totalAmount, depositDeducted);
            double finalPayable = Math.max(0.0, totalAmount - depositDeducted);
            String paymentStatus = (finalPayable <= 0.01)
                    ? AppConstants.PAYMENT_STATUS_PAID
                    : AppConstants.PAYMENT_STATUS_UNPAID;
            String invoiceCode = "INV" + System.currentTimeMillis() % 100000000L;

            String sql = "INSERT INTO invoices (invoice_code, stay_id, booking_id, customer_id, "
                    + "room_charge, service_charge, upgrade_charge, surcharge, deposit_deducted, total_amount, "
                    + "final_payable, paid_amount, payment_status, created_by, notes) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, invoiceCode);
                ps.setInt(2, stay.getStayId());
                if (stay.getBookingId() != null) {
                    ps.setInt(3, stay.getBookingId());
                } else {
                    ps.setNull(3, Types.INTEGER);
                }
                ps.setInt(4, stay.getCustomerId());
                ps.setDouble(5, roomCharge);
                ps.setDouble(6, serviceCharge);
                ps.setDouble(7, upgradeCharge);
                ps.setDouble(8, surcharge);
                ps.setDouble(9, depositDeducted);
                ps.setDouble(10, totalAmount);
                ps.setDouble(11, finalPayable);
                ps.setString(12, paymentStatus);
                if (staffUserId != null) {
                    ps.setInt(13, staffUserId);
                } else {
                    ps.setNull(13, Types.INTEGER);
                }
                ps.setString(14, notes);
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        }
        throw new Exception("Không thể tạo hóa đơn cho phiếu thuê.");
    }
}
