package com.example.myapplication;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class IngredientAdapter extends RecyclerView.Adapter<IngredientAdapter.ViewHolder> {

    private List<Ingredient> ingredientList;

    public IngredientAdapter(List<Ingredient> ingredientList) {
        this.ingredientList = ingredientList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ingredient, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Ingredient ingredient = ingredientList.get(position);
        holder.txtName.setText(ingredient.getName());
        holder.imgIngredient.setImageResource(ingredient.getImageResId());

        // עיצוב לפי בחירה - אם נבחר, תהיה מסגרת צבעונית
        if (ingredient.isSelected()) {
            holder.card.setStrokeWidth(4);
            holder.card.setCardElevation(8f);
        } else {
            holder.card.setStrokeWidth(0);
            holder.card.setCardElevation(2f);
        }

        holder.itemView.setOnClickListener(v -> {
            ingredient.setSelected(!ingredient.isSelected());
            notifyItemChanged(position);
        });
    }

    @Override
    public int getItemCount() { return ingredientList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName;
        ImageView imgIngredient;
        MaterialCardView card;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtIngredientName);
            imgIngredient = itemView.findViewById(R.id.imgIngredient);
            card = itemView.findViewById(R.id.ingredientCard);
        }
    }
}