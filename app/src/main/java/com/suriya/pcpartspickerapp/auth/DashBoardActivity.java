package com.suriya.pcpartspickerapp.auth;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.suriya.pcpartspickerapp.R;
import com.suriya.pcpartspickerapp.ai.AiAssistantActivity;
import com.suriya.pcpartspickerapp.browse.CategoryActivity;
import com.suriya.pcpartspickerapp.cart.CartActivity;

public class DashBoardActivity extends AppCompatActivity
{

    private static final String PREFS_NAME = "pcparts_prefs";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_EMAIL = "email";

    private CardView cardParts, cardCart, cardAi;
    private Button btnParts, btnCart, btnAi, btnLogout, btnExit;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        mAuth = FirebaseAuth.getInstance();

        cardParts = findViewById(R.id.cardParts);
        cardCart = findViewById(R.id.cardCart);
        cardAi = findViewById(R.id.cardAi);
        btnParts = findViewById(R.id.btnParts);
        btnCart = findViewById(R.id.btnCart);
        btnAi = findViewById(R.id.btnAi);
        btnLogout = findViewById(R.id.btnLogout);
        btnExit = findViewById(R.id.btnExit);

        if (mAuth.getCurrentUser() != null) {
            String email = mAuth.getCurrentUser().getEmail();
            Toast.makeText(this, "Logged in as: " + email, Toast.LENGTH_SHORT).show();
        }

        btnParts.setOnClickListener(v -> navigateToBuyParts());
        btnCart.setOnClickListener(v -> navigateToCart());
        btnAi.setOnClickListener(v -> navigateToAi());
        cardParts.setOnClickListener(v -> btnParts.performClick());
        cardCart.setOnClickListener(v -> btnCart.performClick());
        cardAi.setOnClickListener(v -> btnAi.performClick());


        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });


        btnExit.setOnClickListener(v -> {
            finishAffinity();
        });
    }

    private void navigateToBuyParts() {
        Intent intent = new Intent(DashBoardActivity.this,
                CategoryActivity.class);
        startActivity(intent);
    }

    private void navigateToAi() {
        Intent intent = new Intent(DashBoardActivity.this,
                AiAssistantActivity.class);
        startActivity(intent);
    }

    private void navigateToCart() {
        Intent intent = new Intent(DashBoardActivity.this,
                CartActivity.class);
        startActivity(intent);
    }

}

