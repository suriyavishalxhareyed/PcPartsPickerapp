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

public class Cpusview extends AppCompatActivity {

    private CPUAdapter cpuAdapter;
    private ArrayList<String> cpuNames;
    private ArrayList<String> cpuPrices;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.cpucategories);  // Create this layout

        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbarcpu);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("CPUs");

        // RecyclerView setup
        RecyclerView rv = findViewById(R.id.recyclerViewcpu);
        rv.setLayoutManager(new LinearLayoutManager(this));

        // HARDCODED 10 CPUs (for YOUR CPUAdapter)
        cpuNames = new ArrayList<>();cpuNames.add("Intel i7-13700K");cpuNames.add("AMD Ryzen 7 7800X3D");
        cpuNames.add("Intel i5-13600K");cpuNames.add("AMD Ryzen 5 7600X");cpuNames.add("Intel i9-13900K");
        cpuNames.add("AMD Ryzen 9 7950X3D");cpuNames.add("Intel i7-14700K");cpuNames.add("AMD Ryzen 7 7700X");
        cpuNames.add("Intel i5-14600K");cpuNames.add("AMD Ryzen 5 7500F");
        cpuPrices = new ArrayList<>();cpuPrices.add("30000");cpuPrices.add("25000");cpuPrices.add("28000");
        cpuPrices.add("22000");cpuPrices.add("32000");cpuPrices.add("27000");cpuPrices.add("31000");
        cpuPrices.add("26000");cpuPrices.add("25600");cpuPrices.add("23000");
        cpuAdapter = new CPUAdapter(cpuNames,cpuPrices);
        rv.setAdapter(cpuAdapter);
        Button btnViewCart  = findViewById(R.id.btnViewCartCpu);
        Button btnAddToCart = findViewById(R.id.btnAddToCartCpu);
        btnViewCart.setOnClickListener(v ->
                startActivity(new Intent(Cpusview.this, CartActivity.class)));

        btnAddToCart.setOnClickListener(v -> {
            // read selections from adapter
            HashMap<String, Integer> map = cpuAdapter.getSelectedMap();
            for (int i = 0; i < cpuNames.size(); i++) {
                String name  = cpuNames.get(i);
                String price = cpuPrices.get(i);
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

    // Toolbar Search
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_search, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                cpuAdapter.filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                cpuAdapter.filter(newText);
                return true;
            }
        });
        return true;
    }

    // Back button
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

}
