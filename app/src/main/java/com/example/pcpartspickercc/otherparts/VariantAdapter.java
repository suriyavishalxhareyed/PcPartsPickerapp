package com.example.pcpartspickercc.otherparts;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pcpartspickercc.R;

import java.util.ArrayList;
import java.util.List;

public class VariantAdapter extends RecyclerView.Adapter<VariantAdapter.ViewHolder> {

    public interface OnSelectionChangedListener {
        void onSelectionChanged(boolean anySelected);
    }

    private final List<VariantModel> variantList;
    private final OnSelectionChangedListener listener;

    public VariantAdapter(List<VariantModel> variantList,
                          OnSelectionChangedListener listener) {
        this.variantList = variantList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_variant, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VariantModel model = variantList.get(position);

        holder.txtName.setText(model.getName());
        holder.txtPrice.setText("₹" + model.getPrice());
        holder.txtQty.setText(String.valueOf(model.getQuantity()));

        holder.cbSelect.setOnCheckedChangeListener(null);
        holder.cbSelect.setChecked(model.isSelected());

        holder.cbSelect.setOnCheckedChangeListener((buttonView, checked) -> {
            model.setSelected(checked);
            if (!checked) {
                model.setQuantity(0);
                holder.txtQty.setText("0");
            }
            notifySelectionChanged();
        });

        holder.btnPlus.setOnClickListener(v -> {
            int newQty = model.getQuantity() + 1;
            model.setQuantity(newQty);
            holder.txtQty.setText(String.valueOf(newQty));

            if (newQty == 1) {
                model.setSelected(true);
                holder.cbSelect.setChecked(true);
            }
            notifySelectionChanged();
        });

        holder.btnMinus.setOnClickListener(v -> {
            if (model.getQuantity() <= 0) return;

            int newQty = model.getQuantity() - 1;
            model.setQuantity(newQty);
            holder.txtQty.setText(String.valueOf(newQty));

            if (newQty == 0) {
                model.setSelected(false);
                holder.cbSelect.setChecked(false);
            }
            notifySelectionChanged();
        });
    }

    @Override
    public int getItemCount() {
        return variantList.size();
    }

    private void notifySelectionChanged() {
        boolean any = false;
        for (VariantModel v : variantList) {
            if (v.isSelected() && v.getQuantity() > 0) {
                any = true;
                break;
            }
        }
        listener.onSelectionChanged(any);
    }

    public List<VariantModel> getSelectedItems() {
        List<VariantModel> list = new ArrayList<>();
        for (VariantModel v : variantList) {
            if (v.isSelected() && v.getQuantity() > 0) {
                list.add(v);
            }
        }
        return list;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtPrice, txtQty;
        Button btnPlus, btnMinus;
        CheckBox cbSelect;
        ViewHolder(View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            txtPrice = itemView.findViewById(R.id.txtPrice);
            txtQty = itemView.findViewById(R.id.txtQty);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            cbSelect = itemView.findViewById(R.id.cbSelect);
        }
    }
}

