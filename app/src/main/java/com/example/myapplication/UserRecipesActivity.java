package com.example.myapplication;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class UserRecipesActivity extends AppCompatActivity {

    private RecyclerView rvUserRecipes;
    private RecipeAdapter adapter;
    private List<Recipe> userRecipeList;
    private FirebaseFirestore db;
    private String userId;
    private TextView tvNoUserRecipes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_recipes);

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getUid();

        rvUserRecipes = findViewById(R.id.rvUserRecipes);
        tvNoUserRecipes = findViewById(R.id.tvNoUserRecipes);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        userRecipeList = new ArrayList<>();
        rvUserRecipes.setLayoutManager(new LinearLayoutManager(this));
        
        // כאן אנחנו מעבירים 'true' כדי לאפשר את כפתור המחיקה במסך הזה
        adapter = new RecipeAdapter(userRecipeList, true);
        rvUserRecipes.setAdapter(adapter);

        loadUserRecipes();
    }

    private void loadUserRecipes() {
        if (userId == null) return;

        db.collection("user_recipes")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    userRecipeList.clear();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                        Recipe recipe = doc.toObject(Recipe.class);
                        if (recipe != null) {
                            recipe.setId(doc.getId()); // חשוב מאוד למחיקה!
                            userRecipeList.add(recipe);
                        }
                    }
                    
                    if (userRecipeList.isEmpty()) {
                        tvNoUserRecipes.setVisibility(View.VISIBLE);
                        rvUserRecipes.setVisibility(View.GONE);
                    } else {
                        tvNoUserRecipes.setVisibility(View.GONE);
                        rvUserRecipes.setVisibility(View.VISIBLE);
                        adapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> Log.e("Firestore", "Error loading user recipes", e));
    }
}