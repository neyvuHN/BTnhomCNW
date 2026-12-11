package model;

import java.sql.Timestamp;

public class Review {
    private int reviewId;
    private int stayId;
    private int customerId;
    private int rating;
    private String comment;
    private String staffReply;
    private Integer repliedBy;
    private Timestamp repliedAt;
    private String status;
    private Timestamp createdAt;

    // Truong JOIN de hien thi
    private String customerName;
    private String roomTypeName;
    private int roomTypeId;
    private String stayCode;
    private String roomNumber;
    private Timestamp actualCheckIn;
    private Timestamp actualCheckOut;
    private String repliedByName;
    private String repliedByRole;

    public Review() {}

    public int getReviewId() { return reviewId; }
    public void setReviewId(int reviewId) { this.reviewId = reviewId; }

    public int getStayId() { return stayId; }
    public void setStayId(int stayId) { this.stayId = stayId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String getStaffReply() { return staffReply; }
    public void setStaffReply(String staffReply) { this.staffReply = staffReply; }

    public Integer getRepliedBy() { return repliedBy; }
    public void setRepliedBy(Integer repliedBy) { this.repliedBy = repliedBy; }

    public Timestamp getRepliedAt() { return repliedAt; }
    public void setRepliedAt(Timestamp repliedAt) { this.repliedAt = repliedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getRoomTypeName() { return roomTypeName; }
    public void setRoomTypeName(String roomTypeName) { this.roomTypeName = roomTypeName; }

    public int getRoomTypeId() { return roomTypeId; }
    public void setRoomTypeId(int roomTypeId) { this.roomTypeId = roomTypeId; }

    public String getStayCode() { return stayCode; }
    public void setStayCode(String stayCode) { this.stayCode = stayCode; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public Timestamp getActualCheckIn() { return actualCheckIn; }
    public void setActualCheckIn(Timestamp actualCheckIn) { this.actualCheckIn = actualCheckIn; }

    public Timestamp getActualCheckOut() { return actualCheckOut; }
    public void setActualCheckOut(Timestamp actualCheckOut) { this.actualCheckOut = actualCheckOut; }

    public String getRepliedByName() { return repliedByName; }
    public void setRepliedByName(String repliedByName) { this.repliedByName = repliedByName; }

    public String getRepliedByRole() { return repliedByRole; }
    public void setRepliedByRole(String repliedByRole) { this.repliedByRole = repliedByRole; }
}
