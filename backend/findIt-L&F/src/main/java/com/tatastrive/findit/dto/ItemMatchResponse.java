package com.tatastrive.findit.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.tatastrive.findit.enums.ItemStatus;
import com.tatastrive.findit.enums.ItemType;

public class ItemMatchResponse {
    private Long itemId;
    private String itemName;
    private Long categoryId;
    private String categoryName;
    private String description;
    private String location;
    private LocalDate itemDate;
    private String imagePath;
    private ItemType itemType;
    private ItemStatus itemStatus;
    private double matchPercentage;
    private List<String> matchingReasons = new ArrayList<>();

    public ItemMatchResponse() { }

    public ItemMatchResponse(Long itemId, String itemName, Long categoryId,
            String categoryName, String description, String location,
            LocalDate itemDate, String imagePath, ItemType itemType,
            ItemStatus itemStatus, double matchPercentage,
            List<String> matchingReasons) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description;
        this.location = location;
        this.itemDate = itemDate;
        this.imagePath = imagePath;
        this.itemType = itemType;
        this.itemStatus = itemStatus;
        this.matchPercentage = matchPercentage;
        this.matchingReasons = matchingReasons == null ? new ArrayList<>() : matchingReasons;
    }

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public LocalDate getItemDate() { return itemDate; }
    public void setItemDate(LocalDate itemDate) { this.itemDate = itemDate; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public ItemType getItemType() { return itemType; }
    public void setItemType(ItemType itemType) { this.itemType = itemType; }
    public ItemStatus getItemStatus() { return itemStatus; }
    public void setItemStatus(ItemStatus itemStatus) { this.itemStatus = itemStatus; }
    public double getMatchPercentage() { return matchPercentage; }
    public void setMatchPercentage(double matchPercentage) { this.matchPercentage = matchPercentage; }
    public List<String> getMatchingReasons() { return matchingReasons; }
    public void setMatchingReasons(List<String> matchingReasons) { this.matchingReasons = matchingReasons; }
}
