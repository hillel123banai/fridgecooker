package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class RecipeDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_details);

        ImageButton btnBack = findViewById(R.id.btnBack);
        ImageView imgRecipe = findViewById(R.id.imgRecipeDetail);
        TextView txtTitle = findViewById(R.id.txtRecipeTitleDetail);
        TextView txtInstructions = findViewById(R.id.txtInstructions);
        TextView txtCalories = findViewById(R.id.txtCalories);
        TextView txtNutrition = findViewById(R.id.txtNutrition);
        Button btnStartCooking = findViewById(R.id.btnStartCooking);

        // קבלת המתכון
        Recipe recipe = (Recipe) getIntent().getSerializableExtra("recipe");

        if (recipe != null) {
            txtTitle.setText(recipe.getTitle());
            txtInstructions.setText(recipe.getInstructions());
            imgRecipe.setImageResource(recipe.getImageResId());
            txtCalories.setText(recipe.getCalories() + " קלוריות");
            txtNutrition.setText(recipe.getNutritionalValues());

            btnStartCooking.setOnClickListener(v -> {
                Intent intent = new Intent(RecipeDetailsActivity.this, CookingStepActivity.class);
                intent.putExtra("recipe", recipe);
                startActivity(intent);
            });
        }

        // כפתור חזרה
        btnBack.setOnClickListener(v -> finish());
    }
}