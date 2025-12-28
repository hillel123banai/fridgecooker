package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RecipeListActivity extends AppCompatActivity {

    private RecyclerView rvRecipes;
    private RecipeAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_list);

        // כפתור חזרה
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // 1. קבלת הנתונים מהמסך הקודם
        ArrayList<String> selectedIngredients = getIntent().getStringArrayListExtra("selectedIngredients");

        // 2. קישור לרכיבי ה-XML
        LinearLayout layoutNoResults = findViewById(R.id.layoutNoResults);
        rvRecipes = findViewById(R.id.rvRecipes);
        List<Recipe> allRecipes = new ArrayList<>();

        allRecipes.add(new Recipe("שקשוקה ים תיכונית קלאסית",
                Arrays.asList("עגבנייה", "ביצים", "בצל", "שום"),
                "1. במחבת רחבה ועמוקה, מחממים 3 כפות שמן זית ומטגנים בצל קצוץ דק עד לשקיפות.\n" +
                        "2. מוסיפים 4 שיני שום פרוסות ומטגנים דקה נוספת לפתיחת ארומה.\n" +
                        "3. קוצצים 6 עגבניות בשלות ומוסיפים למחבת. מתבלים בכף פפריקה מתוקה, מעט כמון, מלח ופלפל.\n" +
                        "4. מבשלים על אש בינונית כ-15 דקות עד לקבלת רוטב סמיך ועשיר.\n" +
                        "5. יוצרים 'גומחות' ברוטב ושוברים לתוכן את הביצים. מכסים את המחבת ומבשלים 5-7 דקות נוספות.",
                R.drawable.shakshuka,
                450,
                "חלבון: 18ג', פחמימות: 12ג', שומן: 35ג'"));

        allRecipes.add(new Recipe("פסטה פטוצ'יני ברוטב חמאת שום ולימון",
                Arrays.asList("פסטה", "חמאה", "שום"),
                "1. מרתיחים סיר גדול עם מים והרבה מלח, ומבשלים את הפסטה עד לרמת אל-דנטה.\n" +
                        "2. במקביל, ממיסים 50 גרם חמאה במחבת רחבה על אש נמוכה כדי שלא תישרף.\n" +
                        "3. מוסיפים 3 שיני שום כתושות ומטגנים כ-2 דקות תוך ערבוב.\n" +
                        "4. מעבירים את הפסטה ישירות מהסיר למחבת, מוסיפים חצי כוס ממי הבישול של הפסטה ומערבבים היטב ליצירת אמולסיה.\n" +
                        "5. סוחטים חצי לימון טרי מעל ומפזרים פטרוזיליה קצוצה לפני ההגשה.",
                R.drawable.pasta_butter,
                620,
                "חלבון: 14ג', פחמימות: 85ג', שומן: 22ג'"));

        allRecipes.add(new Recipe("פוטטו צ'יפס קריספי בתנור",
                Arrays.asList("תפוח אדמה", "שמן זית"),
                "1. מחממים תנור מראש ל-220 מעלות (חום עליון תחתון או טורבו).\n" +
                        "2. שוטפים היטב 4 תפוחי אדמה גדולים וחותכים אותם לפלחים (וודג'ס).\n" +
                        "3. מייבשים את תפוחי האדמה היטב עם מגבת - זה הסוד לקריספיות!\n" +
                        "4. בקערה גדולה מערבבים את תפוחי האדמה עם 4 כפות שמן זית, מלח גס, פפריקה מעושנת ואבקת שום.\n" +
                        "5. מרפדים תבנית בנייר אפייה, מפזרים את תפוחי האדמה בשכבה אחת (שלא ייגעו זה בזה) ואופים 35-40 דקות עד להזהבה עמוקה.",
                R.drawable.chips,
                380,
                "חלבון: 5ג', פחמימות: 60ג', שומן: 14ג'"));

        allRecipes.add(new Recipe("חביתת ירק משודרגת",
                Arrays.asList("ביצים", "בצל"),
                "1. קוצצים בצל קטן ומטגנים אותו במחבת עם מעט שמן עד שהוא הופך לזהוב ומתקתק.\n" +
                        "2. בקערה נפרדת טורפים 2-3 ביצים עם מלח, פלפל וכף מים (לאוורור).\n" +
                        "3. מוסיפים את הבצל המטוגן לביצים וטורפים שוב.\n" +
                        "4. יוצקים את התערובת חזרה למחבת חמה, מנמיכים את האש ומכסים.\n" +
                        "5. הופכים בזהירות לצד השני לדקה נוספת ומגישים חם.",
                R.drawable.omeleteveggies,
                220,
                "חלבון: 14ג', פחמימות: 2ג', שומן: 16ג'"));

        allRecipes.add(new Recipe("פסטה רוזה איטלקית",
                Arrays.asList("פסטה", "רסק עגבניות", "שמנת לבישול", "שום"),
                "1. מרתיחים סיר עם מים ומלח ומבשלים את הפסטה עד לרמת אל-דנטה.\n" +
                        "2. במחבת רחבה, מטגנים שום כתוש עם מעט שמן זית עד להזהבה קלה.\n" +
                        "3. מוסיפים 2 כפות רסק עגבניות ומטגנים כדקה לפתיחת טעמים.\n" +
                        "4. יוצקים פנימה מיכל שמנת לבישול, מערבבים ומביאים לבעבוע עדין.\n" +
                        "5. מוסיפים מלח, פלפל ומעט מהמים של הפסטה, מאחדים עם הפסטה המוכנה ומגישים.",
                R.drawable.pasta_rose,
                580,
                "חלבון: 12ג', פחמימות: 78ג', שומן: 24ג'"));

        allRecipes.add(new Recipe("קציצות בשר ברוטב עגבניות",
                Arrays.asList("בשר טחון", "בצל", "שום", "רסק עגבניות"),
                "1. בקערה, מערבבים את הבשר הטחון עם בצל קצוץ דק מאוד ותבלינים.\n" +
                        "2. יוצרים כדורים קטנים ומטגנים אותם קלות במחבת עד לסגירה.\n" +
                        "3. בסיר נפרד מכינים רוטב: מטגנים בצל ושום, מוסיפים רסק עגבניות ומים.\n" +
                        "4. מכניסים את הקציצות לרוטב ומבשלים על אש קטנה כ-40 דקות עד שהרוטב מסמיך והקציצות רכות.",
                R.drawable.meatballs,
                480,
                "חלבון: 35ג', פחמימות: 10ג', שומן: 28ג'"));

        allRecipes.add(new Recipe("חזה עוף מוקפץ עם פלפלים",
                Arrays.asList("חזה עוף", "פלפל גמבה", "בצל", "שום"),
                "1. חותכים את חזה העוף לרצועות דקות ואת הפלפלים והבצל לרצועות אורך.\n" +
                        "2. מחממים ווק או מחבת גדולה עם מעט שמן ומטגנים את העוף עד לשינוי צבע.\n" +
                        "3. מוסיפים את הבצל והפלפלים ומקפיצים על חום גבוה כ-5 דקות.\n" +
                        "4. מוסיפים שום כתוש, מלח, ופלפל וממשיכים להקפיץ עוד 2 דקות עד שהירקות מתרככים אך נשארים פריכים.",
                R.drawable.stir_fry,
                320,
                "חלבון: 45ג', פחמימות: 8ג', שומן: 12ג'"));

        allRecipes.add(new Recipe("סלט תפוחי אדמה קלאסי",
                Arrays.asList("תפוח אדמה", "ביצים", "בצל"),
                "1. מבשלים תפוחי אדמה וביצים עד לריכוך מלא ומצננים.\n" +
                        "2. מקלפים וחותכים את תפוחי האדמה והביצים לקוביות שוות.\n" +
                        "3. קוצצים בצל סגול (או ירוק) ומוסיפים לקערה.\n" +
                        "4. מתבלים במלח, פלפל ומעט שמן זית (או מיונז אם יש) ומערבבים בעדינות.",
                R.drawable.potato_salad,
                350,
                "חלבון: 10ג', פחמימות: 45ג', שומן: 15ג'"));
        // סינון מתכונים לפי מה שהמשתמש בחר
        // 4. סינון המתכונים
        List<Recipe> filteredRecipes = new ArrayList<>();
        if (selectedIngredients != null) {
            for (Recipe r : allRecipes) {
                if (selectedIngredients.containsAll(r.getIngredients())) {
                    filteredRecipes.add(r);
                }
            }
        }

        // 5. בדיקה האם נמצאו תוצאות והצגת המסך המתאים
        if (filteredRecipes.isEmpty()) {
            layoutNoResults.setVisibility(View.VISIBLE);
            rvRecipes.setVisibility(View.GONE);
        } else {
            layoutNoResults.setVisibility(View.GONE);
            rvRecipes.setVisibility(View.VISIBLE);

            // הגדרת ה-RecyclerView וה-Adapter
            rvRecipes.setLayoutManager(new LinearLayoutManager(this));
            adapter = new RecipeAdapter(filteredRecipes);
            rvRecipes.setAdapter(adapter);
        }
    }
}