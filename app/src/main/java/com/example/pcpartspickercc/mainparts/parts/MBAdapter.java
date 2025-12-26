package com.example.pcpartspickercc.mainparts.parts;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.pcpartspickercc.R;

import java.util.ArrayList;
import java.util.HashMap;

public class MBAdapter extends RecyclerView.Adapter<MBAdapter.MyViewHoldermb> {

    private ArrayList<String> originalList;
    private ArrayList<String> originalListmb;
    private ArrayList<String> filteredList;
    private ArrayList<String> filteredListmb;
    private HashMap<String, Integer> selectedMap = new HashMap<>();


    public MBAdapter(ArrayList<String> names, ArrayList<String> prices) {
        this.originalList = names;
        this.filteredList = new ArrayList<>(names);
        this.originalListmb = prices;
        this.filteredListmb = new ArrayList<>(prices);
    }

    @Override
    public MyViewHoldermb onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_for_mb, parent, false);
        return new MyViewHoldermb(view);
    }


    @Override
    public void onBindViewHolder(MyViewHoldermb holder, int position) {
        String name  = filteredList.get(position);
        String price = filteredListmb.get(position);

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

    static class MyViewHoldermb extends RecyclerView.ViewHolder {
        TextView txtItemname;
        TextView txtviewprice;
        TextView txtviewquantity;
        CheckBox checkBox;
        Button btnPlus;
        Button btnMinus;
        public MyViewHoldermb(View itemView) {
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
        filteredListmb.clear();
        if (text.isEmpty()) {
            filteredList.addAll(originalList);
            filteredListmb.addAll(originalListmb);
        } else {
            text = text.toLowerCase();
            for (int i = 0; i < originalList.size(); i++) {
                String name = originalList.get(i);
                String price = originalListmb.get(i);
                if (name.toLowerCase().contains(text)) {
                    filteredList.add(name);
                    filteredListmb.add(price);
                }
            }
        }
        notifyDataSetChanged();
    }
}

