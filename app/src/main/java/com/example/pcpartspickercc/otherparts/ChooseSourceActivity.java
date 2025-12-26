package com.example.pcpartspickercc.otherparts;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.pcpartspickercc.R;
import com.example.pcpartspickercc.cart.CartActivity;
import com.example.pcpartspickercc.mainparts.PartsMenuActivity;

public class ChooseSourceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_source);

        Button btnMain = findViewById(R.id.btnMainComponents);
        Button btnOther = findViewById(R.id.btnOtherComponents);
        Button btnViewCart = findViewById(R.id.btnViewCart);
        Toolbar toolbar = findViewById(R.id.toolbarChoose);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("");              // no title
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // back arrow
        }

        toolbar.setNavigationOnClickListener(v -> finish());
        btnMain.setOnClickListener(v ->
                startActivity(new Intent(this, PartsMenuActivity.class)));

        btnOther.setOnClickListener(v ->
                startActivity(new Intent(this, ComponentListActivity.class)));

        btnViewCart.setOnClickListener(v ->
                startActivity(new Intent(this, CartActivity.class)));
    }
}

