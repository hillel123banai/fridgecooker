package com.example.myapplication;

public class Ingredient {
    private String id;
    private String name;
    private int imageResId = -1;
    private String imageUrl; // For user-added ingredients with custom images
    private boolean isSelected = false;
    private boolean isHeader = false;
    private boolean isExpanded = true;
    private String userId; // Null for public ingredients, user ID for private ones

    public Ingredient() {} // Required for Firestore

    public Ingredient(String name, int imageResId) {
        this.name = name;
        this.imageResId = imageResId;
    }

    public Ingredient(String name) {
        this.name = name;
        this.isHeader = true;
    }

    // Constructor for user-added ingredients
    public Ingredient(String name, String imageUrl, String userId) {
        this.name = name;
        this.imageUrl = imageUrl;
        this.userId = userId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getImageResId() { return imageResId; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public boolean isSelected() { return isSelected; }
    public void setSelected(boolean selected) { isSelected = selected; }
    public boolean isHeader() { return isHeader; }
    public void setHeader(boolean header) { isHeader = header; }
    public boolean isExpanded() { return isExpanded; }
    public void setExpanded(boolean expanded) { isExpanded = expanded; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}