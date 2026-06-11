package com.example.myapplication;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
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
    private TextView tvSelectionCount;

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

        // כפתור התנתקות
        findViewById(R.id.ivLogout).setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });

        // כפתור היסטוריה
        findViewById(R.id.ivHistory).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, HistoryActivity.class));
        });

        // כפתור המתכונים שלי (אייקון ספר)
        View ivMyRecipes = findViewById(R.id.ivMyRecipes);
        if (ivMyRecipes != null) {
            ivMyRecipes.setOnClickListener(v -> {
                startActivity(new Intent(MainActivity.this, UserRecipesActivity.class));
            });
        }

        // כפתור הוספת מתכון חדש
        findViewById(R.id.fabAddRecipe).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AddRecipeActivity.class));
        });

        tvSelectionCount = findViewById(R.id.tvSelectionCount);
        rvIngredients = findViewById(R.id.rvIngredients);
        ingredientList = new ArrayList<>();

        // --- רשימת רכיבים ---
        loadIngredients();

        GridLayoutManager layoutManager = new GridLayoutManager(this, 3);
        rvIngredients.setLayoutManager(layoutManager);
        adapter = new IngredientAdapter(ingredientList);
        adapter.setGridLayoutManager(layoutManager);
        
        adapter.setOnSelectionChangedListener(count -> {
            tvSelectionCount.setText("נבחרו: " + count + " רכיבים");
        });
        
        rvIngredients.setAdapter(adapter);

        SearchView searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }
            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });

        findViewById(R.id.btnFindRecipes).setOnClickListener(v -> {
            ArrayList<String> selectedNames = new ArrayList<>();
            for (Ingredient i : ingredientList) {
                if (!i.isHeader() && i.isSelected()) selectedNames.add(i.getName());
            }

            if (selectedNames.isEmpty()) {
                Toast.makeText(this, "בחר לפחות רכיב אחד!", Toast.LENGTH_SHORT).show();
                return;
            }

            ProgressDialog progressDialog = new ProgressDialog(this);
            progressDialog.setTitle("אנא המתן");
            progressDialog.show();

            new Handler().postDelayed(() -> {
                progressDialog.dismiss();
                Intent intent = new Intent(MainActivity.this, RecipeListActivity.class);
                intent.putStringArrayListExtra("selectedIngredients", selectedNames);
                startActivity(intent);
            }, 2000);
        });
    }

    private void loadIngredients() {
        ingredientList.add(new Ingredient("ירקות ופירות"));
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
        ingredientList.add(new Ingredient("כרובית", R.drawable.cauliflower));
        ingredientList.add(new Ingredient("ברוקולי", R.drawable.broccoli));
        ingredientList.add(new Ingredient("תרד", R.drawable.spinach));
        ingredientList.add(new Ingredient("אבוקדו", R.drawable.avocado));
        ingredientList.add(new Ingredient("בטטה", R.drawable.sweet_potato));
        ingredientList.add(new Ingredient("דלעת", R.drawable.pumpkin));
        ingredientList.add(new Ingredient("סלק", R.drawable.beetroot));
        ingredientList.add(new Ingredient("כרוב", R.drawable.cabbage));
        ingredientList.add(new Ingredient("חציל", R.drawable.eggplant));
        ingredientList.add(new Ingredient("תירס", R.drawable.corn));
        ingredientList.add(new Ingredient("אפונה", R.drawable.peas));
        ingredientList.add(new Ingredient("בצל ירוק", R.drawable.green_onion));
        ingredientList.add(new Ingredient("פטרוזיליה", R.drawable.parsley));
        ingredientList.add(new Ingredient("כוסברה", R.drawable.cilantro));

        ingredientList.add(new Ingredient("מוצרי מקרר וחלבי"));
        ingredientList.add(new Ingredient("ביצים", R.drawable.eggs));
        ingredientList.add(new Ingredient("חלב", R.drawable.milk));
        ingredientList.add(new Ingredient("גבינה צהובה", R.drawable.cheese));
        ingredientList.add(new Ingredient("גבינה לבנה", R.drawable.white_cheese));
        ingredientList.add(new Ingredient("חמאה", R.drawable.butter));
        ingredientList.add(new Ingredient("יוגורט", R.drawable.yogurt));
        ingredientList.add(new Ingredient("שמנת לבישול", R.drawable.cream));
        ingredientList.add(new Ingredient("קוטג'", R.drawable.cottage_cheese));
        ingredientList.add(new Ingredient("גבינת מוצרלה", R.drawable.mozzarella));
        ingredientList.add(new Ingredient("גבינת פרמזן", R.drawable.parmesan));
        ingredientList.add(new Ingredient("ריקוטה", R.drawable.ricotta));
        ingredientList.add(new Ingredient("גבינת פטה", R.drawable.feta));
        ingredientList.add(new Ingredient("שמנת חמוצה", R.drawable.sour_cream));

        ingredientList.add(new Ingredient("בשר ודגים"));
        ingredientList.add(new Ingredient("חזה עוף", R.drawable.chicken));
        ingredientList.add(new Ingredient("בשר טחון", R.drawable.minced_meat));
        ingredientList.add(new Ingredient("כרעיים עוף", R.drawable.chicken_legs));
        ingredientList.add(new Ingredient("בשר בקר", R.drawable.beef));
        ingredientList.add(new Ingredient("דג סלמון", R.drawable.salmon));
        ingredientList.add(new Ingredient("דג אמנון", R.drawable.tilapia));
        ingredientList.add(new Ingredient("נקניקיות", R.drawable.sausages));

        ingredientList.add(new Ingredient("מזווה ויבשים"));
        ingredientList.add(new Ingredient("פסטה", R.drawable.pasta));
        ingredientList.add(new Ingredient("אורז", R.drawable.rice));
        ingredientList.add(new Ingredient("קמח", R.drawable.flour));
        ingredientList.add(new Ingredient("סוכר", R.drawable.sugar));
        ingredientList.add(new Ingredient("שמן זית", R.drawable.olive_oil));
        ingredientList.add(new Ingredient("רסק עגבניות", R.drawable.tomato_paste));
        ingredientList.add(new Ingredient("שימורי טונה", R.drawable.tuna));
        ingredientList.add(new Ingredient("גרגירי חומוס", R.drawable.chickpeas));
        ingredientList.add(new Ingredient("עדשים", R.drawable.lentils));
        ingredientList.add(new Ingredient("שעועית", R.drawable.beans));
        ingredientList.add(new Ingredient("קינואה", R.drawable.quinoa));
        ingredientList.add(new Ingredient("בורגול", R.drawable.bulgur));
        ingredientList.add(new Ingredient("דבש", R.drawable.honey));
        ingredientList.add(new Ingredient("טחינה", R.drawable.tahini));
        ingredientList.add(new Ingredient("מיונז", R.drawable.mayonnaise));
        ingredientList.add(new Ingredient("קטשופ", R.drawable.ketchup));
        ingredientList.add(new Ingredient("חרדל", R.drawable.mustard));
        ingredientList.add(new Ingredient("סויה", R.drawable.soy_sauce));
        ingredientList.add(new Ingredient("חומץ", R.drawable.vinegar));
        ingredientList.add(new Ingredient("מלח", R.drawable.salt));
        ingredientList.add(new Ingredient("פלפל שחור", R.drawable.black_pepper));
        ingredientList.add(new Ingredient("פפריקה", R.drawable.paprika));
        ingredientList.add(new Ingredient("כמון", R.drawable.cumin));
        ingredientList.add(new Ingredient("שמרים", R.drawable.yeast));
        ingredientList.add(new Ingredient("אבקת אפייה", R.drawable.baking_powder));
        ingredientList.add(new Ingredient("קקאו", R.drawable.cocoa));
        ingredientList.add(new Ingredient("טופו", R.drawable.tofu));
    }

    private void filter(String text) {
        List<Ingredient> filteredList = new ArrayList<>();
        if (text.isEmpty()) {
            filteredList.addAll(ingredientList);
        } else {
            for (Ingredient item : ingredientList) {
                if (!item.isHeader() && item.getName().toLowerCase().contains(text.toLowerCase())) {
                    filteredList.add(item);
                }
            }
        }
        adapter.filterList(filteredList);
    }
}
