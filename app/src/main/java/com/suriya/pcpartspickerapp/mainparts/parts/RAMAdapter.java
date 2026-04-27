package com.suriya.pcpartspickerapp.mainparts.parts;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.suriya.pcpartspickerapp.R;

import java.util.ArrayList;
import java.util.HashMap;

public class RAMAdapter extends RecyclerView.Adapter<RAMAdapter.MyViewHolderram> {

    private ArrayList<String> originalList;
    private ArrayList<String> originalListram;
    private ArrayList<String> filteredList;
    private ArrayList<String> filteredListram;
    private HashMap<String, Integer> selectedMap = new HashMap<>();


    public RAMAdapter(ArrayList<String> names, ArrayList<String> prices) {
        this.originalList = names;
        this.filteredList = new ArrayList<>(names);
        this.originalListram = prices;
        this.filteredListram = new ArrayList<>(prices);
    }

    @Override
    public MyViewHolderram onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_for_gpu, parent, false); // Reusing GPU row layout
        return new MyViewHolderram(view);
    }

    @Override
    public void onBindViewHolder(MyViewHolderram holder, int position) {
        String name  = filteredList.get(position);
        String price = filteredListram.get(position);

        holder.txtItemname.setText(name);
        holder.txtviewprice.setText("₹ " + price);

        int currentQty = selectedMap.containsKey(name) ? selectedMap.get(name) : 0;
        holder.txtviewquantity.setText(String.valueOf(currentQty));
        boolean checked = currentQty > 0;
        holder.checkBox.setChecked(checked);
        holder.btnPlus.setEnabled(checked);
        holder.btnMinus.setEnabled(checked);

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedMap.put(name, 1);
                holder.txtviewquantity.setText("1");
                holder.btnPlus.setEnabled(true);
                holder.btnMinus.setEnabled(true);
            } else {
                selectedMap.remove(name);
                holder.txtviewquantity.setText("0");
                holder.btnPlus.setEnabled(false);
                holder.btnMinus.setEnabled(false);
            }
        });

        holder.btnPlus.setOnClickListener(v -> {
            if (!holder.btnPlus.isEnabled()) return;
            int q = selectedMap.containsKey(name) ? selectedMap.get(name) : 0;
            q++;
            selectedMap.put(name, q);
            holder.txtviewquantity.setText(String.valueOf(q));
        });

        holder.btnMinus.setOnClickListener(v -> {
            if (!holder.btnMinus.isEnabled()) return;
            int q = selectedMap.containsKey(name) ? selectedMap.get(name) : 0;
            if (q > 1) {
                q--;
                selectedMap.put(name, q);
                holder.txtviewquantity.setText(String.valueOf(q));
            } else {
                selectedMap.remove(name);
                holder.txtviewquantity.setText("0");
                holder.checkBox.setChecked(false);
                holder.btnPlus.setEnabled(false);
                holder.btnMinus.setEnabled(false);
            }
        });
    }

    // expose current selections to the Activity
    public HashMap<String, Integer> getSelectedMap() {
        return selectedMap;
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    static class MyViewHolderram extends RecyclerView.ViewHolder {
        TextView txtItemname;
        TextView txtviewprice;
        TextView txtviewquantity;
        CheckBox checkBox;
        Button btnPlus;
        Button btnMinus;
        public MyViewHolderram(View itemView) {
            super(itemView);
            txtItemname = itemView.findViewById(R.id.txtItemName);
            txtviewprice = itemView.findViewById(R.id.txtPrice);
            txtviewquantity = itemView.findViewById(R.id.txtQuantity);
            checkBox = itemView.findViewById(R.id.checkBox);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
        }
    }

    public void filter(String text) {
        filteredList.clear();
        filteredListram.clear();
        if (text.isEmpty()) {
            filteredList.addAll(originalList);
            filteredListram.addAll(originalListram);
        } else {
            text = text.toLowerCase();
            for (int i = 0; i < originalList.size(); i++) {
                String name = originalList.get(i);
                String price = originalListram.get(i);
                if (name.toLowerCase().contains(text)) {
                    filteredList.add(name);
                    filteredListram.add(price);
                }
            }
        }
        notifyDataSetChanged();
    }
}
