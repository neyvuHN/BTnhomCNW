package model;

import java.sql.Date;
import java.sql.Timestamp;

public class Booking {
    private int bookingId;
    private String bookingCode;
    private int customerId;
    private int roomTypeId;
    private int roomQuantity;
    private int guestCount;
    private String bookingSource;
    private Timestamp bookingDate;
    private Date checkInDate;
    private Date checkOutDate;
    private String specialRequests;
    private double estimatedTotal;
    private double requiredDeposit;
    private double paidDeposit;
    private Timestamp holdExpiresAt;
    private Timestamp depositDueAt;
    private String status;
    private String cancelReason;
    private Timestamp cancelledAt;
    private Integer handledBy;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Truong JOIN de hien thi
    private String customerName;
    private String customerPhone;
    private String roomTypeName;
    private String assignedRooms;
    private String invoiceCode;
    private double invoiceTotalAmount;
    private double invoiceDepositDeducted;
    private double invoiceFinalPayable;
    private double invoicePaidAmount;
    private String invoicePaymentStatus;

    public Booking() {}

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public int getRoomTypeId() { return roomTypeId; }
    public void setRoomTypeId(int roomTypeId) { this.roomTypeId = roomTypeId; }

    public int getRoomQuantity() { return roomQuantity; }
    public void setRoomQuantity(int roomQuantity) { this.roomQuantity = roomQuantity; }

    public int getGuestCount() { return guestCount; }
    public void setGuestCount(int guestCount) { this.guestCount = guestCount; }

    public String getBookingSource() { return bookingSource; }
    public void setBookingSource(String bookingSource) { this.bookingSource = bookingSource; }

    public Timestamp getBookingDate() { return bookingDate; }
    public void setBookingDate(Timestamp bookingDate) { this.bookingDate = bookingDate; }

    public Date getCheckInDate() { return checkInDate; }
    public void setCheckInDate(Date checkInDate) { this.checkInDate = checkInDate; }

    public Date getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(Date checkOutDate) { this.checkOutDate = checkOutDate; }

    public String getSpecialRequests() { return specialRequests; }
    public void setSpecialRequests(String specialRequests) { this.specialRequests = specialRequests; }

    public double getEstimatedTotal() { return estimatedTotal; }
    public void setEstimatedTotal(double estimatedTotal) { this.estimatedTotal = estimatedTotal; }

    public double getRequiredDeposit() { return requiredDeposit; }
    public void setRequiredDeposit(double requiredDeposit) { this.requiredDeposit = requiredDeposit; }

    public double getPaidDeposit() { return paidDeposit; }
    public void setPaidDeposit(double paidDeposit) { this.paidDeposit = paidDeposit; }

    public Timestamp getHoldExpiresAt() { return holdExpiresAt; }
    public void setHoldExpiresAt(Timestamp holdExpiresAt) { this.holdExpiresAt = holdExpiresAt; }

    public Timestamp getDepositDueAt() { return depositDueAt; }
    public void setDepositDueAt(Timestamp depositDueAt) { this.depositDueAt = depositDueAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }

    public Timestamp getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(Timestamp cancelledAt) { this.cancelledAt = cancelledAt; }

    public Integer getHandledBy() { return handledBy; }
    public void setHandledBy(Integer handledBy) { this.handledBy = handledBy; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getRoomTypeName() { return roomTypeName; }
    public void setRoomTypeName(String roomTypeName) { this.roomTypeName = roomTypeName; }

    public String getAssignedRooms() { return assignedRooms; }
    public void setAssignedRooms(String assignedRooms) { this.assignedRooms = assignedRooms; }

    public String getInvoiceCode() { return invoiceCode; }
    public void setInvoiceCode(String invoiceCode) { this.invoiceCode = invoiceCode; }

    public double getInvoiceTotalAmount() { return invoiceTotalAmount; }
    public void setInvoiceTotalAmount(double invoiceTotalAmount) { this.invoiceTotalAmount = invoiceTotalAmount; }

    public double getInvoiceDepositDeducted() { return invoiceDepositDeducted; }
    public void setInvoiceDepositDeducted(double invoiceDepositDeducted) { this.invoiceDepositDeducted = invoiceDepositDeducted; }

    public double getInvoiceFinalPayable() { return invoiceFinalPayable; }
    public void setInvoiceFinalPayable(double invoiceFinalPayable) { this.invoiceFinalPayable = invoiceFinalPayable; }

    public double getInvoicePaidAmount() { return invoicePaidAmount; }
    public void setInvoicePaidAmount(double invoicePaidAmount) { this.invoicePaidAmount = invoicePaidAmount; }

    public String getInvoicePaymentStatus() { return invoicePaymentStatus; }
    public void setInvoicePaymentStatus(String invoicePaymentStatus) { this.invoicePaymentStatus = invoicePaymentStatus; }
}
