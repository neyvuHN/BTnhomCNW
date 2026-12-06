package model;

import java.sql.Timestamp;

public class StayService {
    private int stayServiceId;
    private int stayId;
    private int serviceId;
    private int quantity;
    private double unitPrice;
    private double totalPrice;
    private Timestamp usedAt;
    private Integer recordedBy;
    private String notes;

    // Truong JOIN de hien thi
    private String serviceName;
    private String serviceCode;

    public StayService() {}

    public int getStayServiceId() { return stayServiceId; }
    public void setStayServiceId(int stayServiceId) { this.stayServiceId = stayServiceId; }

    public int getStayId() { return stayId; }
    public void setStayId(int stayId) { this.stayId = stayId; }

    public int getServiceId() { return serviceId; }
    public void setServiceId(int serviceId) { this.serviceId = serviceId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public Timestamp getUsedAt() { return usedAt; }
    public void setUsedAt(Timestamp usedAt) { this.usedAt = usedAt; }

    public Integer getRecordedBy() { return recordedBy; }
    public void setRecordedBy(Integer recordedBy) { this.recordedBy = recordedBy; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public String getServiceCode() { return serviceCode; }
    public void setServiceCode(String serviceCode) { this.serviceCode = serviceCode; }
}
