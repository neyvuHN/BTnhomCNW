package model;

public class Item {
    private String id;
    private String name;
    private String gender;
    private String createdDate;
    private double amount;
    private String categoryId;
    private String categoryName;

    public Item() {}

    public Item(String id, String name, String gender, String createdDate, double amount, String categoryId) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.createdDate = createdDate;
        this.amount = amount;
        this.categoryId = categoryId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getCreatedDate() { return createdDate; }
    public void setCreatedDate(String createdDate) { this.createdDate = createdDate; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
}
