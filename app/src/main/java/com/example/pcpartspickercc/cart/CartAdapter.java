package com.example.pcpartspickercc.cart;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.pcpartspickercc.R;

import java.util.ArrayList;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartVH> {

    private ArrayList<CartItem> items;
    private Runnable onTotalChanged; // callback to update overall total

    public CartAdapter(ArrayList<CartItem> items, Runnable onTotalChanged) {
        this.items = items;
        this.onTotalChanged = onTotalChanged;
    }

    @Override
    public CartVH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.cartrow, parent, false);
        return new CartVH(v);
    }

    @Override
    public void onBindViewHolder(CartVH holder, int position) {
        CartItem item = items.get(position);

        holder.txtName.setText(item.getItemName());
        holder.txtQty.setText(String.valueOf(item.getQuantity()));
        holder.txtTotal.setText("₹ " + item.getTotalPrice());

        holder.btnPlus.setOnClickListener(v -> {
            item.updateQuantity(item.getQuantity() + 1);
            holder.txtQty.setText(String.valueOf(item.getQuantity()));
            holder.txtTotal.setText("₹ " + item.getTotalPrice());
            if (onTotalChanged != null) onTotalChanged.run();
        });

        holder.btnMinus.setOnClickListener(v -> {
            int q = item.getQuantity() - 1;
            if (q <= 0) {
                items.remove(item);
                notifyItemRemoved(holder.getAdapterPosition());
                notifyItemRangeChanged(holder.getAdapterPosition(), items.size());
            } else {
                item.updateQuantity(q);
                holder.txtQty.setText(String.valueOf(item.getQuantity()));
                holder.txtTotal.setText("₹ " + item.getTotalPrice());
            }
            if (onTotalChanged != null) onTotalChanged.run();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CartVH extends RecyclerView.ViewHolder {
        TextView txtName, txtTotal, txtQty;
        Button btnPlus, btnMinus;
        CartVH(View itemView) {
            super(itemView);
            txtName  = itemView.findViewById(R.id.txtCartName);
            txtTotal = itemView.findViewById(R.id.txtCartTotal);
            txtQty   = itemView.findViewById(R.id.txtCartQty);
            btnPlus  = itemView.findViewById(R.id.btnCartPlus);
            btnMinus = itemView.findViewById(R.id.btnCartMinus);
        }
    }
}

