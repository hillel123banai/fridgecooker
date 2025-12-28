package com.example.myapplication;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvIngredients;
    private IngredientAdapter adapter;
    private List<Ingredient> ingredientList;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        findViewById(R.id.ivLogout).setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });

        findViewById(R.id.ivHistory).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, HistoryActivity.class));
        });

        rvIngredients = findViewById(R.id.rvIngredients);
        ingredientList = new ArrayList<>();

        // --- ירקות ופירות ---
        ingredientList.add(new Ingredient("עגבנייה", R.drawable.tomato));
        ingredientList.add(new Ingredient("מלפפון", R.drawable.cucumber));
        ingredientList.add(new Ingredient("בצל", R.drawable.onion));
        ingredientList.add(new Ingredient("שום", R.drawable.garlic));
        ingredientList.add(new Ingredient("תפוח אדמה", R.drawable.potato));
        ingredientList.add(new Ingredient("גזר", R.drawable.carrot));
        ingredientList.add(new Ingredient("פלפל גמבה", R.drawable.pepper));
        ingredientList.add(new Ingredient("חסה", R.drawable.lettuce));
        ingredientList.add(new Ingredient("קישוא", R.drawable.zucchini));
        ingredientList.add(new Ingredient("לימון", R.drawable.lemon));
        ingredientList.add(new Ingredient("פטריות", R.drawable.mushrooms));

// --- מוצרי מקרר וחלבי ---
        ingredientList.add(new Ingredient("ביצים", R.drawable.eggs));
        ingredientList.add(new Ingredient("חלב", R.drawable.milk));
        ingredientList.add(new Ingredient("גבינה צהובה", R.drawable.cheese));
        ingredientList.add(new Ingredient("גבינה לבנה", R.drawable.white_cheese));
        ingredientList.add(new Ingredient("חמאה", R.drawable.butter));
        ingredientList.add(new Ingredient("יוגורט", R.drawable.yogurt));
        ingredientList.add(new Ingredient("שמנת לבישול", R.drawable.cream));

// --- מזווה ויבשים ---
        ingredientList.add(new Ingredient("פסטה", R.drawable.pasta));
        ingredientList.add(new Ingredient("אורז", R.drawable.rice));
        ingredientList.add(new Ingredient("קמח", R.drawable.flour));
        ingredientList.add(new Ingredient("סוכר", R.drawable.sugar));
        ingredientList.add(new Ingredient("שמן זית", R.drawable.olive_oil));
        ingredientList.add(new Ingredient("רסק עגבניות", R.drawable.tomato_paste));
        ingredientList.add(new Ingredient("שימורי טונה", R.drawable.tuna));
        ingredientList.add(new Ingredient("גרגירי חומוס", R.drawable.chickpeas));

// --- בשר וחלבוני ---
        ingredientList.add(new Ingredient("חזה עוף", R.drawable.chicken));
        ingredientList.add(new Ingredient("בשר טחון", R.drawable.minced_meat));


        rvIngredients.setLayoutManager(new GridLayoutManager(this, 3)); // 3 עמודות למראה צפוף ומקצועי
        adapter = new IngredientAdapter(ingredientList);
        rvIngredients.setAdapter(adapter);

        findViewById(R.id.btnFindRecipes).setOnClickListener(v -> {
            ArrayList<String> selectedNames = new ArrayList<>();
            for (Ingredient i : ingredientList) {
                if (i.isSelected()) selectedNames.add(i.getName());
            }

            if (selectedNames.isEmpty()) {
                Toast.makeText(this, "בחר לפחות רכיב אחד!", Toast.LENGTH_SHORT).show();
                return;
            }

            // יצירת דיאלוג הטעינה שביקשת
            ProgressDialog progressDialog = new ProgressDialog(this);
            progressDialog.setTitle("אנא המתן");
            progressDialog.show();

            final String[] dots = {"מחפש מתכונים .", "מחפש מתכונים . .", "מחפש מתכונים . . ."};
            final int[] count = {0};

            Handler handler = new Handler();
            Runnable runnable = new Runnable() {
                @Override
                public void run() {
                    if (count[0] < 4) { // לופ של 2 שניות (500ms * 4)
                        progressDialog.setMessage(dots[count[0] % 3]);
                        count[0]++;
                        handler.postDelayed(this, 500);
                    }
                }
            };
            handler.post(runnable);

            // מעבר למסך הבא אחרי 2 שניות
            new Handler().postDelayed(() -> {
                progressDialog.dismiss();
                Intent intent = new Intent(MainActivity.this, RecipeListActivity.class);
                intent.putStringArrayListExtra("selectedIngredients", selectedNames);
                startActivity(intent);
            }, 2000);
        });
    }
}