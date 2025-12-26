// PartsMenuActivity.java
package com.example.pcpartspickercc.mainparts;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pcpartspickercc.R;
import com.example.pcpartspickercc.cart.CartActivity;

import java.util.ArrayList;

public class PartsMenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parts_menu);

        Toolbar toolbar = findViewById(R.id.toolbarparts);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Select Part");

        RecyclerView rv = findViewById(R.id.recyclerViewParts);
        rv.setLayoutManager(new LinearLayoutManager(this));

        ArrayList<String> parts = new ArrayList<>();
        parts.add("CPUs");
        parts.add("GPUs");
        parts.add("RAM");
        parts.add("SSDs");
        parts.add("Motherboards");

        PartsMenuAdapter adapter = new PartsMenuAdapter(this, parts);
        rv.setAdapter(adapter);
        Button btnViewCart = findViewById(R.id.btnViewCart);
        btnViewCart.setOnClickListener(v -> {
            Intent intent = new Intent(PartsMenuActivity.this,
                    CartActivity.class);
            startActivity(intent);
        });
    }
}

