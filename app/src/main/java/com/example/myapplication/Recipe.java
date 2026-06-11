package com.example.myapplication;

import java.io.Serializable;
import java.util.List;

public class Recipe implements Serializable {
    private String id;
    private String title;
    private List<String> ingredients;
    private String instructions;
    private int imageResId = -1;
    private String imageUrl;
    private int calories;
    private String nutritionalValues;
    private String userId; // To distinguish user recipes

    public Recipe() {} // Required for Firestore

    public Recipe(String title, List<String> ingredients, String instructions, int imageResId, int calories, String nutritionalValues) {
        this.title = title;
        this.ingredients = ingredients;
        this.instructions = instructions;
        this.imageResId = imageResId;
        this.calories = calories;
        this.nutritionalValues = nutritionalValues;
    }

    // Constructor for user-added recipes
    public Recipe(String title, List<String> ingredients, String instructions, String imageUrl, String userId) {
        this.title = title;
        this.ingredients = ingredients;
        this.instructions = instructions;
        this.imageUrl = imageUrl;
        this.userId = userId;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public List<String> getIngredients() { return ingredients; }
    public void setIngredients(List<String> ingredients) { this.ingredients = ingredients; }
    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    public int getImageResId() { return imageResId; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }
    public String getNutritionalValues() { return nutritionalValues; }
    public void setNutritionalValues(String nutritionalValues) { this.nutritionalValues = nutritionalValues; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}