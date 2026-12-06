package model;

import java.sql.Date;
import java.sql.Timestamp;

public class Customer {
    private int customerId;
    private Integer userId;
    private String fullName;
    private Date dob;
    private String gender;
    private String phone;
    private String email;
    private String address;
    private String idNumber;
    private String loyaltyTier;
    private String nextYearTier;
    private double annualSpending;
    private int spendingYear;
    private int loyaltyPoints;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Customer() {}

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public Date getDob() { return dob; }
    public void setDob(Date dob) { this.dob = dob; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public String getLoyaltyTier() { return loyaltyTier; }
    public void setLoyaltyTier(String loyaltyTier) { this.loyaltyTier = loyaltyTier; }

    public String getNextYearTier() { return nextYearTier; }
    public void setNextYearTier(String nextYearTier) { this.nextYearTier = nextYearTier; }

    public double getAnnualSpending() { return annualSpending; }
    public void setAnnualSpending(double annualSpending) { this.annualSpending = annualSpending; }

    public int getSpendingYear() { return spendingYear; }
    public void setSpendingYear(int spendingYear) { this.spendingYear = spendingYear; }

    public int getLoyaltyPoints() { return loyaltyPoints; }
    public void setLoyaltyPoints(int loyaltyPoints) { this.loyaltyPoints = loyaltyPoints; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
