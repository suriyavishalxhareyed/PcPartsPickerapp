package com.suriya.pcpartspickerapp.otherparts;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.suriya.pcpartspickerapp.R;
import com.suriya.pcpartspickerapp.cart.CartActivity;
import com.suriya.pcpartspickerapp.mainparts.PartsMenuActivity;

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
            getSupportActionBar().setTitle("");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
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

