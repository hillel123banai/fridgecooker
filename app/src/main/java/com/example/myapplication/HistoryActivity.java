package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.firebase.ui.firestore.FirestoreRecyclerAdapter;
import com.firebase.ui.firestore.FirestoreRecyclerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.WriteBatch;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView rvHistory;
    private FirestoreRecyclerAdapter<HistoryItem, HistoryViewHolder> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        rvHistory = findViewById(R.id.rvHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnDeleteHistory).setOnClickListener(v -> confirmDeleteHistory());

        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) {
            finish();
            return;
        }

        Query query = FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .collection("history")
                .orderBy("timestamp", Query.Direction.DESCENDING);

        FirestoreRecyclerOptions<HistoryItem> options = new FirestoreRecyclerOptions.Builder<HistoryItem>()
                .setQuery(query, HistoryItem.class)
                .build();

        adapter = new FirestoreRecyclerAdapter<HistoryItem, HistoryViewHolder>(options) {
            @Override
            protected void onBindViewHolder(@NonNull HistoryViewHolder holder, int position, @NonNull HistoryItem model) {
                holder.txtTitle.setText(model.getRecipeTitle());
                
                if (model.getTimestamp() != null) {
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                    holder.txtDate.setText(sdf.format(model.getTimestamp().toDate()));
                } else {
                    holder.txtDate.setText("");
                }
                
                holder.imgRecipe.setImageResource(model.getRecipeImage()); // Local resId

                holder.btnMakeAgain.setOnClickListener(v -> {
                    Toast.makeText(HistoryActivity.this, "בישול חוזר: " + model.getRecipeTitle(), Toast.LENGTH_SHORT).show();
                    // In a real app, you would navigate to RecipeDetailsActivity or CookingStepActivity here
                });
            }

            @NonNull
            @Override
            public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
                return new HistoryViewHolder(view);
            }
        };

        rvHistory.setAdapter(adapter);
    }

    private void confirmDeleteHistory() {
        new AlertDialog.Builder(this)
                .setTitle("מחיקת היסטוריה")
                .setMessage("האם אתה בטוח שברצונך למחוק את כל ההיסטוריה?")
                .setPositiveButton("כן, מחק", (dialog, which) -> deleteHistory())
                .setNegativeButton("ביטול", null)
                .show();
    }

    private void deleteHistory() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .collection("history")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    WriteBatch batch = FirebaseFirestore.getInstance().batch();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        batch.delete(doc.getReference());
                    }
                    batch.commit().addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "ההיסטוריה נמחקה בהצלחה", Toast.LENGTH_SHORT).show();
                    }).addOnFailureListener(e -> {
                        Toast.makeText(this, "שגיאה במחיקה", Toast.LENGTH_SHORT).show();
                    });
                });
    }

    @Override
    protected void onStart() {
        super.onStart();
        adapter.startListening();
    }

    @Override
    protected void onStop() {
        super.onStop();
        adapter.stopListening();
    }

    public static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtDate;
        ImageView imgRecipe;
        Button btnMakeAgain;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtHistoryTitle);
            txtDate = itemView.findViewById(R.id.txtHistoryDate);
            imgRecipe = itemView.findViewById(R.id.imgHistoryRecipe);
            btnMakeAgain = itemView.findViewById(R.id.btnMakeAgain);
        }
    }
}