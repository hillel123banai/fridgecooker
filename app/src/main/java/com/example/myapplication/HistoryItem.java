package com.example.myapplication;

import com.google.firebase.Timestamp;

public class HistoryItem {
    private String recipeTitle;
    private int recipeImage;
    private Timestamp timestamp;

    public HistoryItem() {
        // Required empty public constructor for Firestore
    }

    public HistoryItem(String recipeTitle, int recipeImage, Timestamp timestamp) {
        this.recipeTitle = recipeTitle;
        this.recipeImage = recipeImage;
        this.timestamp = timestamp;
    }

    public String getRecipeTitle() {
        return recipeTitle;
    }

    public void setRecipeTitle(String recipeTitle) {
        this.recipeTitle = recipeTitle;
    }

    public int getRecipeImage() {
        return recipeImage;
    }

    public void setRecipeImage(int recipeImage) {
        this.recipeImage = recipeImage;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }
}