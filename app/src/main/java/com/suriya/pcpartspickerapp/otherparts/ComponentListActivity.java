package com.suriya.pcpartspickerapp.otherparts;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suriya.pcpartspickerapp.R;
import com.suriya.pcpartspickerapp.cart.CartActivity;

import java.util.ArrayList;
import java.util.List;

public class ComponentListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_component_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Other Components");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        RecyclerView recyclerView = findViewById(R.id.rvComponents);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<String> components = new ArrayList<>();
        components.add("Monitor");
        components.add("Mouse");
        components.add("Keyboard");
        components.add("Computer Case");

        ComponentAdapter adapter = new ComponentAdapter(components, componentName -> {
            Intent intent = new Intent(
                    ComponentListActivity.this,
                    com.suriya.pcpartspickerapp.mainparts.parts.GenericPartSelectionActivity.class
            );
            intent.putExtra("CATEGORY", componentName);
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        Button btnViewCart = findViewById(R.id.btnViewCart);
        btnViewCart.setOnClickListener(v ->
                startActivity(new Intent(
                        ComponentListActivity.this,
                        CartActivity.class
                )));
    }
}

