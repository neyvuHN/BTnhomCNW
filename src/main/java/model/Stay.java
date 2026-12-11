package model;

import java.sql.Date;
import java.sql.Timestamp;

public class Stay {
    private int stayId;
    private String stayCode;
    private Integer bookingId;
    private int customerId;
    private int roomId;
    private Timestamp actualCheckIn;
    private Date expectedCheckOut;
    private Timestamp actualCheckOut;
    private double nightlyRate;
    private String status;
    private Integer checkedInBy;
    private Integer checkedOutBy;
    private String notes;

    // Truong JOIN de hien thi
    private String customerName;
    private String roomNumber;
    private String roomTypeName;
    private double paidDeposit;
    private double requiredDeposit;
    private double bookingEstimatedTotal;

    public Stay() {}

    public int getStayId() { return stayId; }
    public void setStayId(int stayId) { this.stayId = stayId; }

    public String getStayCode() { return stayCode; }
    public void setStayCode(String stayCode) { this.stayCode = stayCode; }

    public Integer getBookingId() { return bookingId; }
    public void setBookingId(Integer bookingId) { this.bookingId = bookingId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public Timestamp getActualCheckIn() { return actualCheckIn; }
    public void setActualCheckIn(Timestamp actualCheckIn) { this.actualCheckIn = actualCheckIn; }

    public Date getExpectedCheckOut() { return expectedCheckOut; }
    public void setExpectedCheckOut(Date expectedCheckOut) { this.expectedCheckOut = expectedCheckOut; }

    public Timestamp getActualCheckOut() { return actualCheckOut; }
    public void setActualCheckOut(Timestamp actualCheckOut) { this.actualCheckOut = actualCheckOut; }

    public double getNightlyRate() { return nightlyRate; }
    public void setNightlyRate(double nightlyRate) { this.nightlyRate = nightlyRate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getCheckedInBy() { return checkedInBy; }
    public void setCheckedInBy(Integer checkedInBy) { this.checkedInBy = checkedInBy; }

    public Integer getCheckedOutBy() { return checkedOutBy; }
    public void setCheckedOutBy(Integer checkedOutBy) { this.checkedOutBy = checkedOutBy; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getRoomTypeName() { return roomTypeName; }
    public void setRoomTypeName(String roomTypeName) { this.roomTypeName = roomTypeName; }

    public double getPaidDeposit() { return paidDeposit; }
    public void setPaidDeposit(double paidDeposit) { this.paidDeposit = paidDeposit; }

    public double getRequiredDeposit() { return requiredDeposit; }
    public void setRequiredDeposit(double requiredDeposit) { this.requiredDeposit = requiredDeposit; }

    public double getBookingEstimatedTotal() { return bookingEstimatedTotal; }
    public void setBookingEstimatedTotal(double bookingEstimatedTotal) { this.bookingEstimatedTotal = bookingEstimatedTotal; }
}
