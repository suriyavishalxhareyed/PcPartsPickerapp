package com.suriya.pcpartspickerapp.browse;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suriya.pcpartspickerapp.R;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    private final List<String> categories;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(String category);
    }

    public CategoryAdapter(List<String> categories, OnItemClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String category = categories.get(position);
        holder.tvCategoryName.setText(category);

        int iconRes = R.drawable.ic_cpu; // default
        switch (category) {
            case "CPUs": iconRes = R.drawable.ic_cpu; break;
            case "GPUs": iconRes = R.drawable.ic_gpu; break;
            case "Motherboards": iconRes = R.drawable.ic_motherboard; break;
            case "RAM": iconRes = R.drawable.ic_ram; break;
            case "SSDs": iconRes = R.drawable.ic_ssd; break;
            case "Monitor": iconRes = R.drawable.ic_monitor; break;
            case "Mouse": iconRes = R.drawable.ic_mouse; break;
            case "Keyboard": iconRes = R.drawable.ic_keyboard; break;
            case "Computer Case": iconRes = R.drawable.ic_case; break;
        }
        holder.ivCategoryIcon.setImageResource(iconRes);

        holder.itemView.setOnClickListener(v -> listener.onItemClick(category));
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName;
        android.widget.ImageView ivCategoryIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
        }
    }
}
