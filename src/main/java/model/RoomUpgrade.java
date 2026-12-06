package model;

import java.sql.Timestamp;

public class RoomUpgrade {
    private int upgradeId;
    private int stayId;
    private int oldRoomId;
    private int newRoomId;
    private Timestamp changedAt;
    private String reason;
    private double priceDifference;
    private Integer handledBy;

    // Truong JOIN de hien thi
    private String oldRoomNumber;
    private String newRoomNumber;

    public RoomUpgrade() {}

    public int getUpgradeId() { return upgradeId; }
    public void setUpgradeId(int upgradeId) { this.upgradeId = upgradeId; }

    public int getStayId() { return stayId; }
    public void setStayId(int stayId) { this.stayId = stayId; }

    public int getOldRoomId() { return oldRoomId; }
    public void setOldRoomId(int oldRoomId) { this.oldRoomId = oldRoomId; }

    public int getNewRoomId() { return newRoomId; }
    public void setNewRoomId(int newRoomId) { this.newRoomId = newRoomId; }

    public Timestamp getChangedAt() { return changedAt; }
    public void setChangedAt(Timestamp changedAt) { this.changedAt = changedAt; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public double getPriceDifference() { return priceDifference; }
    public void setPriceDifference(double priceDifference) { this.priceDifference = priceDifference; }

    public Integer getHandledBy() { return handledBy; }
    public void setHandledBy(Integer handledBy) { this.handledBy = handledBy; }

    public String getOldRoomNumber() { return oldRoomNumber; }
    public void setOldRoomNumber(String oldRoomNumber) { this.oldRoomNumber = oldRoomNumber; }

    public String getNewRoomNumber() { return newRoomNumber; }
    public void setNewRoomNumber(String newRoomNumber) { this.newRoomNumber = newRoomNumber; }
}
