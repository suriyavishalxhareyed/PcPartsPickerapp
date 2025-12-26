package com.example.pcpartspickercc.cart;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pcpartspickercc.login.DashBoardActivity;
import com.example.pcpartspickercc.R;

import java.util.ArrayList;

public class CartActivity extends AppCompatActivity {

    private RecyclerView rvCart;
    private Button btnProceedToPay;
    private TextView tvCartTotal;   // TextView in activity_cart.xml to show total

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
        btnProceedToPay = findViewById(R.id.btnProceedToPay);
        tvCartTotal = findViewById(R.id.tvCartTotal);

        // 1. Get items from global cart
        cartItems = CartItem.getCart();

        // 2. Set up adapter with total-changed callbac
        cartAdapter = new CartAdapter(cartItems, this::recalculateTotal);
        rvCart.setLayoutManager(new LinearLayoutManager(this));
        rvCart.setAdapter(cartAdapter);

        recalculateTotal();

        btnProceedToPay.setOnClickListener(v -> {
            if (currentTotal == 0) {
                Toast.makeText(this,
                        "Your cart is empty. Add items before paying.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(CartActivity.this, PaymentActivity.class);
            intent.putExtra("total_amount", currentTotal);
            startActivity(intent);

            // Clear global cart after starting payment
            CartItem.getCart().clear();
            currentTotal = 0;
        });
    }
    @Override
    protected void onResume() {
        super.onResume();
        cartItems = CartItem.getCart();   // will be empty after payment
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

        btnProceedToPay.setEnabled(currentTotal > 0);
    }

}

