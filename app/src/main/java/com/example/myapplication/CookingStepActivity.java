package com.example.myapplication;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CookingStepActivity extends AppCompatActivity {

    private Recipe recipe;
    private List<String> steps;
    private int currentStep = 0;

    private TextView txtTitle, txtCount, txtInstruction;
    private Button btnNext, btnPrev;
    private ImageButton btnClose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cooking_step);

        txtTitle = findViewById(R.id.txtRecipeTitleStep);
        txtCount = findViewById(R.id.txtStepCount);
        txtInstruction = findViewById(R.id.txtInstructionStep);
        btnNext = findViewById(R.id.btnNextStep);
        btnPrev = findViewById(R.id.btnPrevStep);
        btnClose = findViewById(R.id.btnCloseCooking);

        recipe = (Recipe) getIntent().getSerializableExtra("recipe");

        if (recipe != null) {
            txtTitle.setText(recipe.getTitle());
            parseSteps(recipe.getInstructions());
            showStep(0);
        }

        btnNext.setOnClickListener(v -> {
            if (currentStep < steps.size() - 1) {
                currentStep++;
                showStep(currentStep);
            } else {
                btnNext.setEnabled(false); // Prevent multiple clicks
                finishCooking();
            }
        });

        btnPrev.setOnClickListener(v -> {
            if (currentStep > 0) {
                currentStep--;
                showStep(currentStep);
            }
        });
        
        btnClose.setOnClickListener(v -> showExitConfirmation());
    }

    private void parseSteps(String instructions) {
        steps = new ArrayList<>();
        if (instructions != null) {
            String[] lines = instructions.split("\n");
            for (String line : lines) {
                if (!line.trim().isEmpty()) {
                    steps.add(line.trim());
                }
            }
        }
        if (steps.isEmpty()) {
            steps.add("אין הוראות זמינות למתכון זה.");
        }
    }

    private void showStep(int index) {
        currentStep = index;
        txtCount.setText("שלב " + (index + 1) + " מתוך " + steps.size());
        txtInstruction.setText(steps.get(index));

        btnPrev.setEnabled(index > 0);

        if (index == steps.size() - 1) {
            btnNext.setText("סיום");
            btnNext.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF8F00"))); // Orange
        } else {
            btnNext.setText("הבא");
            btnNext.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50"))); // Green
        }
    }

    private void showExitConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("הפסקת מתכון")
                .setMessage("האם אתה בטוח שברצונך להפסיק את המתכון באמצע?")
                .setPositiveButton("כן, צא", (dialog, which) -> {
                    finish(); // Just close, don't save to history
                })
                .setNegativeButton("לא, המשך", null)
                .show();
    }

    private void finishCooking() {
        // Optimistic update: Navigate immediately without waiting for network
        Toast.makeText(this, "כל הכבוד! המתכון נשמר בהיסטוריה", Toast.LENGTH_SHORT).show();
        
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            Map<String, Object> historyItem = new HashMap<>();
            historyItem.put("recipeTitle", recipe.getTitle());
            historyItem.put("recipeImage", recipe.getImageResId());
            historyItem.put("timestamp", FieldValue.serverTimestamp());

            // Fire and forget
            db.collection("users").document(user.getUid())
                    .collection("history")
                    .add(historyItem);
        }
        
        navigateToHome();
    }

    private void navigateToHome() {
        Intent intent = new Intent(CookingStepActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}