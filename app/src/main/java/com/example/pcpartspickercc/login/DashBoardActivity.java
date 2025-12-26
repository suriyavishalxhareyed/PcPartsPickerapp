package com.example.pcpartspickercc.login;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.widget.Toast;

import com.example.pcpartspickercc.R;
import com.example.pcpartspickercc.cart.CartActivity;
import com.example.pcpartspickercc.otherparts.ChooseSourceActivity;

public class DashBoardActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "pcparts_prefs";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_EMAIL = "email";

    private CardView cardParts, cardCart;
    private Button btnParts, btnCart, btnLogout, btnExit;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        cardParts = findViewById(R.id.cardParts);
        cardCart = findViewById(R.id.cardCart);
        btnParts = findViewById(R.id.btnParts);
        btnCart = findViewById(R.id.btnCart);
        btnLogout = findViewById(R.id.btnLogout);
        btnExit = findViewById(R.id.btnExit);
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String email = prefs.getString(KEY_EMAIL, "user");
        Toast.makeText(this, "Logged in as: " + email, Toast.LENGTH_SHORT).show();
        btnParts.setOnClickListener(v -> navigateToBuyParts());
        btnCart.setOnClickListener(v -> navigateToCart());
        cardParts.setOnClickListener(v -> btnParts.performClick());
        cardCart.setOnClickListener(v -> btnCart.performClick());

        // Logout: clear prefs and go back to login
        btnLogout.setOnClickListener(v -> {
            SharedPreferences.Editor editor =
                    getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
            editor.clear();
            editor.apply();

            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Exit app: finish all activities
        btnExit.setOnClickListener(v -> {
            finishAffinity();   // closes the whole task [web:155]
        });
    }

    private void navigateToBuyParts() {
        Intent intent = new Intent(DashBoardActivity.this,
                ChooseSourceActivity.class);
        startActivity(intent);
    }

    private void navigateToCart() {
        Intent intent = new Intent(DashBoardActivity.this,
                CartActivity.class);
        startActivity(intent);
    }

}

