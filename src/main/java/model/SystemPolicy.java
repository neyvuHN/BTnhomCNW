package model;

import java.sql.Timestamp;

public class SystemPolicy {
    private String policyKey;
    private String policyValue;
    private String description;
    private Timestamp updatedAt;

    public SystemPolicy() {}

    public SystemPolicy(String policyKey, String policyValue, String description) {
        this.policyKey = policyKey;
        this.policyValue = policyValue;
        this.description = description;
    }

    public String getPolicyKey() { return policyKey; }
    public void setPolicyKey(String policyKey) { this.policyKey = policyKey; }

    public String getPolicyValue() { return policyValue; }
    public void setPolicyValue(String policyValue) { this.policyValue = policyValue; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
