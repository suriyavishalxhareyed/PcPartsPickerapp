package com.example.pcpartspickercc.mainparts.parts;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pcpartspickercc.cart.CartActivity;
import com.example.pcpartspickercc.cart.CartItem;
import com.example.pcpartspickercc.R;

import java.util.ArrayList;
import java.util.HashMap;

public class Ramsview extends AppCompatActivity {

    private RAMAdapter ramAdapter;
    private ArrayList<String> ramNames;
    private ArrayList<String> ramPrices;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ramcategories);

        Toolbar toolbar = findViewById(R.id.toolbarram);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("RAM");

        RecyclerView rv = findViewById(R.id.recyclerViewram);
        rv.setLayoutManager(new LinearLayoutManager(this));

        ramNames = new ArrayList<>();
        ramNames.add("Corsair Vengeance 16GB 3200MHz");
        ramNames.add("Corsair Vengeance 32GB 3600MHz");
        ramNames.add("G.Skill Trident Z 16GB 3600MHz");
        ramNames.add("G.Skill Trident Z 32GB 4000MHz");
        ramNames.add("Kingston Fury 16GB 3200MHz");

        ramPrices = new ArrayList<>();
        ramPrices.add("4500");
        ramPrices.add("8500");
        ramPrices.add("5200");
        ramPrices.add("11000");
        ramPrices.add("4300");

        ramAdapter = new RAMAdapter(ramNames, ramPrices);
        rv.setAdapter(ramAdapter);
        Button btnViewCart  = findViewById(R.id.btnViewCartRam);
        Button btnAddToCart = findViewById(R.id.btnAddToCartRam);

        btnViewCart.setOnClickListener(v ->
                startActivity(new Intent(Ramsview.this, CartActivity.class)));

        btnAddToCart.setOnClickListener(v -> {
            // read selections from adapter
            HashMap<String, Integer> map = ramAdapter.getSelectedMap();
            for (int i = 0; i < ramNames.size(); i++) {
                String name  = ramNames.get(i);
                String price = ramPrices.get(i);
                if (map.containsKey(name)) {
                    int qty = map.get(name);
                    // now REALLY add to CartItem
                    CartItem.setCheckedOne(name, price);      // start at 1
                    if (qty > 1) {
                        // add remaining (qty - 1)
                        CartItem.add(name, price, qty - 1);
                    }
                }
            }
            Toast.makeText(this, "Items added to cart", Toast.LENGTH_SHORT).show();
            finish(); // go back to parts selection menu
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_search, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                ramAdapter.filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                ramAdapter.filter(newText);
                return true;
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

