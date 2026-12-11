package model;

import java.sql.Timestamp;

public class RoomType {
    private int roomTypeId;
    private String typeCode;
    private String typeName;
    private String description;
    private int standardCapacity;
    private String amenities;
    private double basePrice;
    private String imageUrl;
    private boolean active;
    private Timestamp createdAt;

    // Truong bo sung phuc vu tim kiem & de xuat phong (Muc 3.12 - B6)
    private int availableCount;
    private int matchScore;
    private String matchSummary;
    private int matchedAmenitiesCount;
    private double averageRating;
    private int reviewCount;

    public RoomType() {}

    public int getRoomTypeId() { return roomTypeId; }
    public void setRoomTypeId(int roomTypeId) { this.roomTypeId = roomTypeId; }

    public String getTypeCode() { return typeCode; }
    public void setTypeCode(String typeCode) { this.typeCode = typeCode; }

    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getStandardCapacity() { return standardCapacity; }
    public void setStandardCapacity(int standardCapacity) { this.standardCapacity = standardCapacity; }

    public String getAmenities() { return amenities; }
    public void setAmenities(String amenities) { this.amenities = amenities; }

    public double getBasePrice() { return basePrice; }
    public void setBasePrice(double basePrice) { this.basePrice = basePrice; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public int getAvailableCount() { return availableCount; }
    public void setAvailableCount(int availableCount) { this.availableCount = availableCount; }

    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }

    public String getMatchSummary() { return matchSummary; }
    public void setMatchSummary(String matchSummary) { this.matchSummary = matchSummary; }

    public int getMatchedAmenitiesCount() { return matchedAmenitiesCount; }
    public void setMatchedAmenitiesCount(int matchedAmenitiesCount) { this.matchedAmenitiesCount = matchedAmenitiesCount; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }
}
