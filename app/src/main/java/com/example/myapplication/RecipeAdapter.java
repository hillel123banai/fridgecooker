package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.ViewHolder> {

    private List<Recipe> recipeList;
    private boolean isDeleteVisible = false;

    public RecipeAdapter(List<Recipe> recipeList) {
        this.recipeList = recipeList;
    }

    public RecipeAdapter(List<Recipe> recipeList, boolean isDeleteVisible) {
        this.recipeList = recipeList;
        this.isDeleteVisible = isDeleteVisible;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recipe, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Recipe recipe = recipeList.get(position);
        holder.txtTitle.setText(recipe.getTitle());
        
        // הצגת תמונה (אפליקטיבית או מקישור)
        if (recipe.getImageResId() != -1 && recipe.getImageResId() != 0) {
            holder.imgRecipe.setImageResource(recipe.getImageResId());
        } else if (recipe.getImageUrl() != null && !recipe.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext()).load(recipe.getImageUrl()).into(holder.imgRecipe);
        }

        // לוגיקת מחיקה פשוטה לבגרות
        if (isDeleteVisible) {
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> {
                new AlertDialog.Builder(v.getContext())
                    .setTitle("מחיקה")
                    .setMessage("למחוק את המתכון?")
                    .setPositiveButton("כן", (d, w) -> {
                        if (recipe.getId() != null) {
                            FirebaseFirestore.getInstance().collection("user_recipes").document(recipe.getId()).delete();
                        }
                        int currentPos = holder.getAdapterPosition();
                        recipeList.remove(currentPos);
                        notifyItemRemoved(currentPos);
                    }).show();
            });
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), RecipeDetailsActivity.class);
            intent.putExtra("recipe", recipe);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() { return recipeList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle;
        ImageView imgRecipe;
        View btnDelete;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtRecipeTitle);
            imgRecipe = itemView.findViewById(R.id.imgRecipe);
            btnDelete = itemView.findViewById(R.id.btnDeleteRecipe);
        }
    }
}