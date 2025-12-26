package com.example.pcpartspickercc.cart;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pcpartspickercc.login.DashBoardActivity;
import com.example.pcpartspickercc.R;

public class PaymentActivity extends AppCompatActivity {

    private TextView tvAmount;
    private Button btnPay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        tvAmount = findViewById(R.id.tvAmount);
        btnPay = findViewById(R.id.btnPay);
        int amount = getIntent().getIntExtra("total_amount", 0);
        tvAmount.setText("₹ " + amount);

        btnPay.setOnClickListener(v -> {
            Toast.makeText(this, "Payment successful!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, DashBoardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}

