package com.suriya.pcpartspickerapp.mainparts.parts;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suriya.pcpartspickerapp.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class GenericPartAdapter extends RecyclerView.Adapter<GenericPartAdapter.PartViewHolder> {

    private final List<String> originalNames;
    private final List<String> originalPrices;
    private List<String> filteredNames;
    private List<String> filteredPrices;
    private final HashMap<String, Integer> selectedMap = new HashMap<>();

    public GenericPartAdapter(List<String> names, List<String> prices) {
        this.originalNames = names;
        this.originalPrices = prices;
        this.filteredNames = new ArrayList<>(names);
        this.filteredPrices = new ArrayList<>(prices);
    }

    @NonNull
    @Override
    public PartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Reusing row_for_gpu as a generic row layout
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_for_gpu, parent, false);
        return new PartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PartViewHolder holder, int position) {
        String name = filteredNames.get(position);
        String price = filteredPrices.get(position);

        holder.txtItemName.setText(name);
        holder.txtPrice.setText("₹ " + price);

        int currentQty = selectedMap.getOrDefault(name, 0);
        holder.txtQuantity.setText(String.valueOf(currentQty));
        
        boolean isChecked = currentQty > 0;
        holder.checkBox.setOnCheckedChangeListener(null); // Clear listener before setting state
        holder.checkBox.setChecked(isChecked);
        
        holder.btnPlus.setEnabled(isChecked);
        holder.btnMinus.setEnabled(isChecked);

        holder.checkBox.setOnCheckedChangeListener((buttonView, isCheckedNow) -> {
            if (isCheckedNow) {
                selectedMap.put(name, 1);
                holder.txtQuantity.setText("1");
                holder.btnPlus.setEnabled(true);
                holder.btnMinus.setEnabled(true);
            } else {
                selectedMap.remove(name);
                holder.txtQuantity.setText("0");
                holder.btnPlus.setEnabled(false);
                holder.btnMinus.setEnabled(false);
            }
        });

        holder.btnPlus.setOnClickListener(v -> {
            int q = selectedMap.getOrDefault(name, 0) + 1;
            selectedMap.put(name, q);
            holder.txtQuantity.setText(String.valueOf(q));
        });

        holder.btnMinus.setOnClickListener(v -> {
            int q = selectedMap.getOrDefault(name, 0);
            if (q > 1) {
                q--;
                selectedMap.put(name, q);
                holder.txtQuantity.setText(String.valueOf(q));
            } else {
                selectedMap.remove(name);
                holder.txtQuantity.setText("0");
                holder.checkBox.setChecked(false);
                holder.btnPlus.setEnabled(false);
                holder.btnMinus.setEnabled(false);
            }
        });
    }

    @Override
    public int getItemCount() {
        return filteredNames.size();
    }

    public HashMap<String, Integer> getSelectedMap() {
        return selectedMap;
    }

    public void filter(String text) {
        filteredNames = new ArrayList<>();
        filteredPrices = new ArrayList<>();
        if (text.isEmpty()) {
            filteredNames.addAll(originalNames);
            filteredPrices.addAll(originalPrices);
        } else {
            String query = text.toLowerCase();
            for (int i = 0; i < originalNames.size(); i++) {
                if (originalNames.get(i).toLowerCase().contains(query)) {
                    filteredNames.add(originalNames.get(i));
                    filteredPrices.add(originalPrices.get(i));
                }
            }
        }
        notifyDataSetChanged();
    }

    public void updateData(List<String> names, List<String> prices) {
        this.originalNames.clear();
        this.originalNames.addAll(names);
        this.originalPrices.clear();
        this.originalPrices.addAll(prices);
        this.filteredNames = new ArrayList<>(names);
        this.filteredPrices = new ArrayList<>(prices);
        this.selectedMap.clear();
        notifyDataSetChanged();
    }

    static class PartViewHolder extends RecyclerView.ViewHolder {
        TextView txtItemName, txtPrice, txtQuantity;
        CheckBox checkBox;
        Button btnPlus, btnMinus;

        PartViewHolder(View itemView) {
            super(itemView);
            txtItemName = itemView.findViewById(R.id.txtItemName);
            txtPrice = itemView.findViewById(R.id.txtPrice);
            txtQuantity = itemView.findViewById(R.id.txtQuantity);
            checkBox = itemView.findViewById(R.id.checkBox);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
        }
    }
}
