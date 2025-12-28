package com.example.myapplication; // וודא שזה שם החבילה שלך

public class Ingredient {
    private String name;
    private int imageResId;
    private boolean isSelected = false;

    public Ingredient(String name, int imageResId) {
        this.name = name;
        this.imageResId = imageResId;
    }

    public String getName() { return name; }
    public int getImageResId() { return imageResId; }
    public boolean isSelected() { return isSelected; }
    public void setSelected(boolean selected) { isSelected = selected; }
}