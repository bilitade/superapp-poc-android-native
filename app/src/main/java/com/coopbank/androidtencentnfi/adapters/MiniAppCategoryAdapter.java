package com.coopbank.androidtencentnfi.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.coopbank.androidtencentnfi.models.MiniAppCategory;
import com.coopbank.androidtencentnfi.R;

import java.util.List;

public class MiniAppCategoryAdapter extends RecyclerView.Adapter<MiniAppCategoryAdapter.CategoryViewHolder> {

    private final List<MiniAppCategory> categories;
    private final Context context;

    public MiniAppCategoryAdapter(Context context, List<MiniAppCategory> categories) {
        this.context = context;
        this.categories = categories;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        MiniAppCategory category = categories.get(position);
        // Use getters here
        holder.categoryLabel.setText(category.getCategoryName());

        MiniAppAdapter miniAppAdapter = new MiniAppAdapter(context, category.getMiniApps());
        holder.recyclerView.setLayoutManager(new GridLayoutManager(context, 3));
        holder.recyclerView.setAdapter(miniAppAdapter);
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView categoryLabel;
        RecyclerView recyclerView;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryLabel = itemView.findViewById(R.id.categoryLabel);
            recyclerView = itemView.findViewById(R.id.innerRecyclerView);
        }
    }
}
