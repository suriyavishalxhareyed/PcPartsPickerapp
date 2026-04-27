package com.suriya.pcpartspickerapp.browse;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.suriya.pcpartspickerapp.R;
import com.suriya.pcpartspickerapp.api.PriceResponse;
import com.suriya.pcpartspickerapp.api.RetrofitClient;
import com.suriya.pcpartspickerapp.cart.CartItem;
import com.suriya.pcpartspickerapp.model.Product;

import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private final List<Product> productList;
    private final Context context;

    public ProductAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = productList.get(position);

        holder.txtName.setText(product.getName());
        holder.txtPrice.setText("₹" + product.getPrice());
        holder.txtPrice.setTextColor(android.graphics.Color.parseColor("#388E3C")); // Match modern Green
        
        holder.ratingBar.setRating((float) product.getRating());

        // Load image using Glide
        Glide.with(context)
                .load(product.getImageUrl())
                .placeholder(R.drawable.ic_launcher_background) // placeholder
                .into(holder.imgProduct);

        holder.btnAddCart.setOnClickListener(v -> {
            CartItem.add(product.getName(), String.valueOf(product.getPrice()), 1, product.getAmazonUrl(), product.getAsin());
            Intent intent = new Intent(context, com.suriya.pcpartspickerapp.cart.CartActivity.class);
            context.startActivity(intent);
        });

        holder.btnAmazon.setOnClickListener(v -> {
            String asin = product.getAsin();
            if (asin != null && !asin.isEmpty()) {
                // Use the more direct add-to-cart gateway
                String cartUrl = "https://www.amazon.in/gp/aws/cart/add.html?ASIN.1=" + asin + "&Quantity.1=1";
                openUrl(cartUrl);
            } else {
                openUrl(product.getAmazonUrl());
            }
        });
    }

    private void openUrl(String url) {
        if (url != null && !url.isEmpty()) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            context.startActivity(intent);
        } else {
            Toast.makeText(context, "Link not available", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView txtName, txtPrice;
        RatingBar ratingBar;
        Button btnAddCart, btnAmazon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            txtName = itemView.findViewById(R.id.txtProductName);
            txtPrice = itemView.findViewById(R.id.txtProductPrice);
            ratingBar = itemView.findViewById(R.id.rbProductRating);
            btnAddCart = itemView.findViewById(R.id.btnAddCart);
            btnAmazon = itemView.findViewById(R.id.btnAmazon);
        }
    }
}
