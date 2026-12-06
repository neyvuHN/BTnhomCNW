package model;

import java.sql.Timestamp;

public class Invoice {
    private int invoiceId;
    private String invoiceCode;
    private Integer stayId;
    private Integer bookingId;
    private int customerId;
    private double roomCharge;
    private double serviceCharge;
    private double upgradeCharge;
    private double surcharge;
    private double tierDiscountAmount;
    private int pointsUsed;
    private double pointsDiscountAmount;
    private double depositDeducted;
    private double previousPaidAmount;
    private double totalAmount;
    private double finalPayable;
    private double paidAmount;
    private String paymentStatus;
    private Timestamp issuedAt;
    private Integer createdBy;
    private String notes;

    // Truong JOIN de hien thi
    private String customerName;
    private String roomNumber;

    public Invoice() {}

    public int getInvoiceId() { return invoiceId; }
    public void setInvoiceId(int invoiceId) { this.invoiceId = invoiceId; }

    public String getInvoiceCode() { return invoiceCode; }
    public void setInvoiceCode(String invoiceCode) { this.invoiceCode = invoiceCode; }

    public Integer getStayId() { return stayId; }
    public void setStayId(Integer stayId) { this.stayId = stayId; }

    public Integer getBookingId() { return bookingId; }
    public void setBookingId(Integer bookingId) { this.bookingId = bookingId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public double getRoomCharge() { return roomCharge; }
    public void setRoomCharge(double roomCharge) { this.roomCharge = roomCharge; }

    public double getServiceCharge() { return serviceCharge; }
    public void setServiceCharge(double serviceCharge) { this.serviceCharge = serviceCharge; }

    public double getUpgradeCharge() { return upgradeCharge; }
    public void setUpgradeCharge(double upgradeCharge) { this.upgradeCharge = upgradeCharge; }

    public double getSurcharge() { return surcharge; }
    public void setSurcharge(double surcharge) { this.surcharge = surcharge; }

    public double getTierDiscountAmount() { return tierDiscountAmount; }
    public void setTierDiscountAmount(double tierDiscountAmount) { this.tierDiscountAmount = tierDiscountAmount; }

    public int getPointsUsed() { return pointsUsed; }
    public void setPointsUsed(int pointsUsed) { this.pointsUsed = pointsUsed; }

    public double getPointsDiscountAmount() { return pointsDiscountAmount; }
    public void setPointsDiscountAmount(double pointsDiscountAmount) { this.pointsDiscountAmount = pointsDiscountAmount; }

    public double getDepositDeducted() { return depositDeducted; }
    public void setDepositDeducted(double depositDeducted) { this.depositDeducted = depositDeducted; }

    public double getPreviousPaidAmount() { return previousPaidAmount; }
    public void setPreviousPaidAmount(double previousPaidAmount) { this.previousPaidAmount = previousPaidAmount; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public double getFinalPayable() { return finalPayable; }
    public void setFinalPayable(double finalPayable) { this.finalPayable = finalPayable; }

    public double getPaidAmount() { return paidAmount; }
    public void setPaidAmount(double paidAmount) { this.paidAmount = paidAmount; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public Timestamp getIssuedAt() { return issuedAt; }
    public void setIssuedAt(Timestamp issuedAt) { this.issuedAt = issuedAt; }

    public Integer getCreatedBy() { return createdBy; }
    public void setCreatedBy(Integer createdBy) { this.createdBy = createdBy; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
}
