package com.example.myapplication;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.List;

public class IngredientAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    private List<Ingredient> ingredientList; // Current display list (can be filtered or collapsed)
    private List<Ingredient> ingredientListFull; // The master list of all ingredients
    private OnSelectionChangedListener selectionChangedListener;

    public interface OnSelectionChangedListener {
        void onSelectionChanged(int count);
    }

    public void setOnSelectionChangedListener(OnSelectionChangedListener listener) {
        this.selectionChangedListener = listener;
    }

    public IngredientAdapter(List<Ingredient> ingredientList) {
        this.ingredientListFull = new ArrayList<>(ingredientList);
        this.ingredientList = new ArrayList<>(ingredientList);
    }

    public void filterList(List<Ingredient> filteredList) {
        this.ingredientList = filteredList;
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return ingredientList.get(position).isHeader() ? TYPE_HEADER : TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ingredient, parent, false);
            return new ItemViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            HeaderViewHolder headerHolder = (HeaderViewHolder) holder;
            Ingredient header = ingredientList.get(position);
            headerHolder.txtHeader.setText(header.getName());
            
            if (header.isExpanded()) {
                headerHolder.imgExpand.setRotation(180);
            } else {
                headerHolder.imgExpand.setRotation(0);
            }

            headerHolder.itemView.setOnClickListener(v -> {
                int currentPos = holder.getBindingAdapterPosition();
                if (currentPos == RecyclerView.NO_POSITION) return;

                boolean isExpanded = header.isExpanded();
                header.setExpanded(!isExpanded);
                
                if (isExpanded) {
                    collapseSection(currentPos, header);
                } else {
                    expandSection(currentPos, header);
                }
            });

        } else if (holder instanceof ItemViewHolder) {
            ItemViewHolder itemHolder = (ItemViewHolder) holder;
            Ingredient ingredient = ingredientList.get(position);
            itemHolder.txtName.setText(ingredient.getName());
            itemHolder.imgIngredient.setImageResource(ingredient.getImageResId());

            String name = ingredient.getName();
            if (name.equals("פלפל שחור") || name.equals("אבקת אפייה")) {
                itemHolder.card.setCardBackgroundColor(Color.WHITE);
                itemHolder.txtName.setTextColor(Color.BLACK);
            } else {
                itemHolder.card.setCardBackgroundColor(Color.parseColor("#333333"));
                itemHolder.txtName.setTextColor(Color.WHITE);
            }

            if (ingredient.isSelected()) {
                itemHolder.card.setStrokeWidth(4);
                itemHolder.card.setCardElevation(8f);
                itemHolder.imgCheck.setVisibility(View.VISIBLE);
            } else {
                itemHolder.card.setStrokeWidth(0);
                itemHolder.card.setCardElevation(2f);
                itemHolder.imgCheck.setVisibility(View.GONE);
            }

            itemHolder.itemView.setOnClickListener(v -> {
                ingredient.setSelected(!ingredient.isSelected());
                int currentPos = holder.getBindingAdapterPosition();
                if (currentPos != RecyclerView.NO_POSITION) {
                    notifyItemChanged(currentPos);
                    updateSelectionCount();
                }
            });
        }
    }

    private void updateSelectionCount() {
        if (selectionChangedListener != null) {
            int count = 0;
            for (Ingredient ingredient : ingredientListFull) {
                if (!ingredient.isHeader() && ingredient.isSelected()) {
                    count++;
                }
            }
            selectionChangedListener.onSelectionChanged(count);
        }
    }

    private void collapseSection(int position, Ingredient header) {
        int count = 0;
        int nextPos = position + 1;
        while (nextPos < ingredientList.size() && !ingredientList.get(nextPos).isHeader()) {
            ingredientList.remove(nextPos);
            count++;
        }
        notifyItemRangeRemoved(position + 1, count);
        notifyItemChanged(position);
    }

    private void expandSection(int position, Ingredient header) {
        int fullListIndex = ingredientListFull.indexOf(header);
        if (fullListIndex == -1) return;

        List<Ingredient> itemsToAdd = new ArrayList<>();
        int nextPos = fullListIndex + 1;
        while (nextPos < ingredientListFull.size() && !ingredientListFull.get(nextPos).isHeader()) {
            itemsToAdd.add(ingredientListFull.get(nextPos));
            nextPos++;
        }

        ingredientList.addAll(position + 1, itemsToAdd);
        notifyItemRangeInserted(position + 1, itemsToAdd.size());
        notifyItemChanged(position);
    }

    @Override
    public int getItemCount() { return ingredientList.size(); }

    public void setGridLayoutManager(GridLayoutManager layoutManager) {
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return getItemViewType(position) == TYPE_HEADER ? layoutManager.getSpanCount() : 1;
            }
        });
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView txtName;
        ImageView imgIngredient;
        ImageView imgCheck;
        MaterialCardView card;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtIngredientName);
            imgIngredient = itemView.findViewById(R.id.imgIngredient);
            imgCheck = itemView.findViewById(R.id.imgCheck);
            card = itemView.findViewById(R.id.ingredientCard);
        }
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView txtHeader;
        ImageView imgExpand;

        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            txtHeader = itemView.findViewById(R.id.txtHeader);
            imgExpand = itemView.findViewById(R.id.imgExpand);
        }
    }
}