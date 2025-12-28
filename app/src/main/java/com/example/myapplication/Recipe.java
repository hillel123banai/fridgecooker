package com.example.myapplication;

import java.io.Serializable;
import java.util.List;

public class Recipe implements Serializable {
    private String title;
    private List<String> ingredients; // רשימת הרכיבים הדרושים
    private String instructions;      // שלבי ההכנה
    private int imageResId;           // תמונת המנה המוכנה
    private int calories;             // קלוריות
    private String nutritionalValues; // ערך תזונתי

    public Recipe(String title, List<String> ingredients, String instructions, int imageResId, int calories, String nutritionalValues) {
        this.title = title;
        this.ingredients = ingredients;
        this.instructions = instructions;
        this.imageResId = imageResId;
        this.calories = calories;
        this.nutritionalValues = nutritionalValues;
    }

    // Getters
    public String getTitle() { return title; }
    public List<String> getIngredients() { return ingredients; }
    public String getInstructions() { return instructions; }
    public int getImageResId() { return imageResId; }
    public int getCalories() { return calories; }
    public String getNutritionalValues() { return nutritionalValues; }
}