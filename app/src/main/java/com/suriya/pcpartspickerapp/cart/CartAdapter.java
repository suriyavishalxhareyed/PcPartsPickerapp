package com.suriya.pcpartspickerapp.cart;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.suriya.pcpartspickerapp.R;

import java.util.ArrayList;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartVH> {

    private ArrayList<CartItem> items;
    private Runnable onTotalChanged;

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

        if (item.getAmazonUrl() != null && !item.getAmazonUrl().isEmpty()) {
            holder.btnAmazon.setVisibility(View.VISIBLE);
            holder.btnAmazon.setOnClickListener(v -> {
                String asin = item.getAsin();
                String url;
                if (asin != null && !asin.isEmpty()) {
                    // Try to use a more direct add-to-cart link for the specific item
                    url = "https://www.amazon.in/gp/aws/cart/add.html?ASIN.1=" + asin + "&Quantity.1=" + item.getQuantity();
                } else {
                    url = item.getAmazonUrl();
                }
                openUrl(v.getContext(), url);
            });
        } else {
            holder.btnAmazon.setVisibility(View.GONE);
        }

        holder.btnPlus.setOnClickListener(v -> {
            item.updateQuantity(item.getQuantity() + 1);
            holder.txtQty.setText(String.valueOf(item.getQuantity()));
            holder.txtTotal.setText("₹ " + item.getTotalPrice());
            if (onTotalChanged != null) onTotalChanged.run();
        });

        holder.btnMinus.setOnClickListener(v -> {
            int q = item.getQuantity() - 1;
            if (q <= 0) {
                String nameToRemove = item.getItemName();
                CartItem.removeOne(nameToRemove);
                notifyDataSetChanged(); // Refresh to show item removed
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

    private void openUrl(android.content.Context context, String url) {
        if (url != null && !url.isEmpty()) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            context.startActivity(intent);
        } else {
            Toast.makeText(context, "Link not available", Toast.LENGTH_SHORT).show();
        }
    }

    static class CartVH extends RecyclerView.ViewHolder {
        TextView txtName, txtTotal, txtQty;
        Button btnPlus, btnMinus, btnAmazon;
        CartVH(View itemView) {
            super(itemView);
            txtName  = itemView.findViewById(R.id.txtCartName);
            txtTotal = itemView.findViewById(R.id.txtCartTotal);
            txtQty   = itemView.findViewById(R.id.txtCartQty);
            btnPlus  = itemView.findViewById(R.id.btnCartPlus);
            btnMinus = itemView.findViewById(R.id.btnCartMinus);
            btnAmazon = itemView.findViewById(R.id.btnCartAmazon);
        }
    }
}
