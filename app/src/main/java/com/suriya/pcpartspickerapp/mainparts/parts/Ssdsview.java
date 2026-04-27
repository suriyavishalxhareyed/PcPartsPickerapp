package com.suriya.pcpartspickerapp.mainparts.parts;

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

import com.suriya.pcpartspickerapp.cart.CartActivity;
import com.suriya.pcpartspickerapp.cart.CartItem;
import com.suriya.pcpartspickerapp.utils.AmazonAsinMapper;
import com.suriya.pcpartspickerapp.R;

import java.util.ArrayList;
import java.util.HashMap;

public class Ssdsview extends AppCompatActivity {

    private SSDAdapter ssdAdapter;
    private ArrayList<String> ssdNames;
    private ArrayList<String> ssdPrices;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ssdcategories);

        Toolbar toolbar = findViewById(R.id.toolbarrival);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("SSDs");

        RecyclerView rv = findViewById(R.id.recyclerViewssd);
        rv.setLayoutManager(new LinearLayoutManager(this));

        ssdNames = new ArrayList<>();
        ssdNames.add("Samsung 970 EVO Plus 500GB");
        ssdNames.add("Samsung 980 PRO 1TB");
        ssdNames.add("WD Blue SN570 1TB");
        ssdNames.add("Crucial P3 Plus 1TB");
        ssdNames.add("Kingston NV2 500GB");

        ssdPrices = new ArrayList<>();
        ssdPrices.add("4500");
        ssdPrices.add("9000");
        ssdPrices.add("5200");
        ssdPrices.add("6000");
        ssdPrices.add("3800");

        ssdAdapter = new SSDAdapter(ssdNames, ssdPrices);
        rv.setAdapter(ssdAdapter);
        Button btnViewCart  = findViewById(R.id.btnViewCartSsd);
        Button btnAddToCart = findViewById(R.id.btnAddToCartSsd);

        btnViewCart.setOnClickListener(v ->
                startActivity(new Intent(Ssdsview.this, CartActivity.class)));

        btnAddToCart.setOnClickListener(v -> {
            // read selections from adapter
            HashMap<String, Integer> map = ssdAdapter.getSelectedMap();
            if (map.isEmpty()) {
                Toast.makeText(this, "Please select at least one item", Toast.LENGTH_SHORT).show();
                return;
            }
            for (int i = 0; i < ssdNames.size(); i++) {
                String name  = ssdNames.get(i);
                String price = ssdPrices.get(i);
                if (map.containsKey(name)) {
                    int qty = map.get(name);
                    
                    AmazonAsinMapper.AmazonInfo info = AmazonAsinMapper.getInfo(name);
                    if (info != null) {
                        CartItem.add(name, price, qty, info.url, info.asin);
                    } else {
                        CartItem.add(name, price, qty);
                    }
                }
            }
            Toast.makeText(this, "Items added to cart", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, CartActivity.class));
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
                ssdAdapter.filter(query);
                return true;
            }
            @Override
            public boolean onQueryTextChange(String newText) {
                ssdAdapter.filter(newText);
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
