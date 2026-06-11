package com.example.myapplication;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class AddRecipeActivity extends AppCompatActivity {

    private View layoutStep1, layoutStep2;
    private ImageView ivRecipeImage;
    private EditText etRecipeTitle, etInstructions;
    private RecyclerView rvSelectIngredients;
    private IngredientAdapter adapter;
    private List<Ingredient> ingredientList;
    private Uri selectedImageUri;
    private FirebaseFirestore db;
    private String userId;

    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    ivRecipeImage.setImageURI(selectedImageUri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getUid();

        layoutStep1 = findViewById(R.id.layoutStep1);
        layoutStep2 = findViewById(R.id.layoutStep2);
        ivRecipeImage = findViewById(R.id.ivRecipeImage);
        etRecipeTitle = findViewById(R.id.etRecipeTitle);
        etInstructions = findViewById(R.id.etInstructions);
        rvSelectIngredients = findViewById(R.id.rvSelectIngredients);

        // כפתור בחירת תמונה
        findViewById(R.id.cardAddImage).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            pickImageLauncher.launch(intent);
        });

        // כפתור מעבר לשלב 2
        findViewById(R.id.btnNextStep).setOnClickListener(v -> {
            if (etRecipeTitle.getText().toString().isEmpty()) {
                Toast.makeText(this, "חובה להזין שם למנה", Toast.LENGTH_SHORT).show();
                return;
            }
            layoutStep1.setVisibility(View.GONE);
            layoutStep2.setVisibility(View.VISIBLE);
        });

        // כפתור חזרה לשלב 1
        findViewById(R.id.btnBackStep).setOnClickListener(v -> {
            layoutStep2.setVisibility(View.GONE);
            layoutStep1.setVisibility(View.VISIBLE);
        });

        setupIngredientsList();
        findViewById(R.id.btnAddCustomIngredient).setOnClickListener(v -> showAddIngredientDialog());
        findViewById(R.id.btnSaveRecipe).setOnClickListener(v -> saveRecipeToFirestore());
    }

    private void setupIngredientsList() {
        ingredientList = new ArrayList<>();
        // הוספת כמה רכיבי בסיס
        ingredientList.add(new Ingredient("עגבנייה", R.drawable.tomato));
        ingredientList.add(new Ingredient("מלפפון", R.drawable.cucumber));
        ingredientList.add(new Ingredient("בצל", R.drawable.onion));
        ingredientList.add(new Ingredient("שום", R.drawable.garlic));

        rvSelectIngredients.setLayoutManager(new LinearLayoutManager(this));
        adapter = new IngredientAdapter(ingredientList);
        rvSelectIngredients.setAdapter(adapter);
    }

    private void showAddIngredientDialog() {
        EditText input = new EditText(this);
        new AlertDialog.Builder(this)
                .setTitle("רכיב חדש")
                .setView(input)
                .setPositiveButton("הוסף", (d, w) -> {
                    String name = input.getText().toString();
                    if (!name.isEmpty()) {
                        Ingredient ing = new Ingredient(name, null, userId);
                        ingredientList.add(0, ing);
                        adapter.notifyItemInserted(0);
                    }
                }).show();
    }

    private void saveRecipeToFirestore() {
        String title = etRecipeTitle.getText().toString();
        String desc = etInstructions.getText().toString();
        List<String> selected = new ArrayList<>();
        for (Ingredient i : ingredientList) {
            if (i.isSelected()) selected.add(i.getName());
        }

        if (selected.isEmpty()) {
            Toast.makeText(this, "בחר לפחות רכיב אחד", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("שומר...");
        pd.show();

        // יצירת אובייקט המתכון
        Recipe recipe = new Recipe(title, selected, desc, 
                selectedImageUri != null ? selectedImageUri.toString() : null, userId);

        // שמירה ל-Firebase
        db.collection("user_recipes").add(recipe)
                .addOnSuccessListener(doc -> {
                    pd.dismiss();
                    Toast.makeText(this, "נשמר!", Toast.LENGTH_SHORT).show();
                    finish(); // חזרה למסך הבית
                })
                .addOnFailureListener(e -> {
                    pd.dismiss();
                    Toast.makeText(this, "שגיאה", Toast.LENGTH_SHORT).show();
                });
    }
}