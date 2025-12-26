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

public class Gpusview extends AppCompatActivity {

    private GPUAdapter gpuAdapter;
    private ArrayList<String> gpuNames;
    private ArrayList<String> gpuPrices;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.gpucategories);

        Toolbar toolbar = findViewById(R.id.toolbargpu);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("GPUs");

        RecyclerView rv = findViewById(R.id.recyclerViewgpu);
        rv.setLayoutManager(new LinearLayoutManager(this));

        gpuNames = new ArrayList<>();
        gpuNames.add("NVIDIA RTX 4070");
        gpuNames.add("NVIDIA RTX 4080");
        gpuNames.add("NVIDIA RTX 4090");
        gpuNames.add("AMD RX 7700 XT");
        gpuNames.add("AMD RX 7800 XT");

        gpuPrices = new ArrayList<>();
        gpuPrices.add("60000");
        gpuPrices.add("90000");
        gpuPrices.add("140000");
        gpuPrices.add("55000");
        gpuPrices.add("65000");

        gpuAdapter = new GPUAdapter(gpuNames, gpuPrices);
        rv.setAdapter(gpuAdapter);
        Button btnViewCart  = findViewById(R.id.btnViewCartGpu);
        Button btnAddToCart = findViewById(R.id.btnAddToCartGpu);

        btnViewCart.setOnClickListener(v ->
                startActivity(new Intent(Gpusview.this, CartActivity.class)));

        btnAddToCart.setOnClickListener(v -> {
            // read selections from adapter
            HashMap<String, Integer> map = gpuAdapter.getSelectedMap();
            for (int i = 0; i < gpuNames.size(); i++) {
                String name  = gpuNames.get(i);
                String price = gpuPrices.get(i);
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
                gpuAdapter.filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                gpuAdapter.filter(newText);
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
