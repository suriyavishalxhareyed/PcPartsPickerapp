package com.suriya.pcpartspickerapp.cart;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suriya.pcpartspickerapp.auth.DashBoardActivity;
import com.suriya.pcpartspickerapp.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CartActivity extends AppCompatActivity {

    private RecyclerView rvCart;
    private TextView tvCartTotal;

    private ArrayList<CartItem> cartItems;
    private CartAdapter cartAdapter;

    private int currentTotal = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        // Toolbar back to dashboard
        Toolbar toolbar = findViewById(R.id.toolbarCart);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> {
            Intent intent = new Intent(CartActivity.this, DashBoardActivity.class);
            startActivity(intent);
            finish();
        });

        rvCart = findViewById(R.id.rvCart);
        tvCartTotal = findViewById(R.id.tvCartTotal);
        cartItems = CartItem.getCart();
        cartAdapter = new CartAdapter(cartItems, this::recalculateTotal);
        rvCart.setLayoutManager(new LinearLayoutManager(this));
        rvCart.setAdapter(cartAdapter);

        recalculateTotal();

        Button btnBuyOnAmazon = findViewById(R.id.btnBuyOnAmazon);
        btnBuyOnAmazon.setOnClickListener(v -> {
            if (cartItems == null || cartItems.isEmpty()) {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }

            // Consolidate by ASIN to prevent empty cart issues on Amazon
            Map<String, Integer> consolidatedAsins = new HashMap<>();
            ArrayList<CartItem> searchItems = new ArrayList<>();

            for (CartItem item : cartItems) {
                String asin = item.getAsin();
                if (asin != null && !asin.isEmpty()) {
                    // 🛡️ Clean ASIN one last time before consolidation
                    String cleanAsin = asin.replaceAll("[^a-zA-Z0-9]", "").trim().toUpperCase();
                    if (!cleanAsin.isEmpty()) {
                        consolidatedAsins.put(cleanAsin, consolidatedAsins.getOrDefault(cleanAsin, 0) + item.getQuantity());
                    } else {
                        searchItems.add(item);
                    }
                } else {
                    searchItems.add(item);
                }
            }

            int totalItems = consolidatedAsins.size() + searchItems.size();
            String message = searchItems.isEmpty()
                    ? "We'll add all " + totalItems + " item(s) directly to your Amazon cart."
                    : "We'll open Amazon search for " + totalItems + " item(s). Search the item on Amazon and click 'Add to Cart' there.";

            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Buy on Amazon")
                .setMessage(message)
                .setPositiveButton("Open Amazon", (dialog, which) -> {
                    // Step 1: Items with ASINs → direct batch add-to-cart
                    if (!consolidatedAsins.isEmpty()) {
                        Uri.Builder builder = Uri.parse("https://www.amazon.in/gp/aws/cart/add.html").buildUpon();
                        int i = 1;
                        for (Map.Entry<String, Integer> entry : consolidatedAsins.entrySet()) {
                            builder.appendQueryParameter("ASIN." + i, entry.getKey());
                            builder.appendQueryParameter("Quantity." + i, String.valueOf(entry.getValue()));
                            i++;
                        }
                        
                        String finalUrl = builder.build().toString();
                        android.util.Log.d("CartActivity", "Opening Batch Amazon URL: " + finalUrl);
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl));
                        startActivity(intent);
                    } else if (!searchItems.isEmpty()) {
                        // Step 2: Only if NO ASIN items exist, open search for the first search item
                        // (Opening multiple browser tabs at once is unreliable in Android)
                        CartItem firstSearch = searchItems.get(0);
                        String encodedName = Uri.encode(firstSearch.getItemName());
                        String searchUrl = "https://www.amazon.in/s?k=" + encodedName;
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl)));
                        
                        if (searchItems.size() > 1) {
                            Toast.makeText(this, "Opening Amazon for: " + firstSearch.getItemName() + ". Please search for others manually.", Toast.LENGTH_LONG).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
        });

        Button btnClearCart = findViewById(R.id.btnClearCart);
        btnClearCart.setOnClickListener(v -> {
            CartItem.clear();
            cartItems.clear();
            cartAdapter.notifyDataSetChanged();
            recalculateTotal();
            Toast.makeText(this, "Cart cleared", Toast.LENGTH_SHORT).show();
        });
    }
    @Override
    protected void onResume() {
        super.onResume();
        cartItems = CartItem.getCart();
        cartAdapter.notifyDataSetChanged();
        recalculateTotal();
    }

    private void recalculateTotal() {
        int sum = 0;
        for (CartItem item : cartItems) {
            sum += Integer.parseInt(item.getTotalPrice());
        }
        currentTotal = sum;
        tvCartTotal.setText("Total: ₹ " + currentTotal);
    }

}

