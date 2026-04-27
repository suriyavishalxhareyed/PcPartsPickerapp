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

import com.suriya.pcpartspickerapp.R;
import com.suriya.pcpartspickerapp.cart.CartActivity;
import com.suriya.pcpartspickerapp.cart.CartItem;
import com.suriya.pcpartspickerapp.model.Product;
import com.suriya.pcpartspickerapp.repository.ProductRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GenericPartSelectionActivity extends AppCompatActivity {

    private GenericPartAdapter adapter;
    private List<Product> productList = new ArrayList<>();
    private String category;
    private ProductRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_generic_part_selection);

        category = getIntent().getStringExtra("CATEGORY");
        if (category == null) category = "Parts";

        repository = new ProductRepository();

        Toolbar toolbar = findViewById(R.id.toolbarGeneric);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(category);
        }

        RecyclerView rv = findViewById(R.id.recyclerViewGeneric);
        rv.setLayoutManager(new LinearLayoutManager(this));
        
        // Initialize adapter with empty lists initially
        adapter = new GenericPartAdapter(new ArrayList<>(), new ArrayList<>());
        rv.setAdapter(adapter);

        loadData();

        Button btnViewCart = findViewById(R.id.btnViewCartGeneric);
        Button btnAddToCart = findViewById(R.id.btnAddToCartGeneric);

        btnViewCart.setOnClickListener(v ->
                startActivity(new Intent(this, CartActivity.class)));

        btnAddToCart.setOnClickListener(v -> {
            HashMap<String, Integer> map = adapter.getSelectedMap();
            if (map.isEmpty()) {
                Toast.makeText(this, "Please select at least one item", Toast.LENGTH_SHORT).show();
                return;
            }
            for (Map.Entry<String, Integer> entry : map.entrySet()) {
                String name = entry.getKey();
                int qty = entry.getValue();
                
                Product p = findProductByName(name);
                if (p != null) {
                    CartItem.add(p.getName(), String.valueOf(p.getPrice()), qty, p.getAmazonUrl(), p.getAsin());
                } else {
                    // Fallback (should not happen with dynamic data)
                    CartItem.add(name, "0", qty);
                }
            }
            Toast.makeText(this, "Items added to cart", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, CartActivity.class));
            finish();
        });
    }

    private void loadData() {
        // Map category names to appropriate search queries for Amazon
        String searchQuery = category;
        if (category.equalsIgnoreCase("CPUs")) searchQuery = "desktop processor intel amd";
        else if (category.equalsIgnoreCase("GPUs")) searchQuery = "gaming graphics card nvidia amd";
        else if (category.equalsIgnoreCase("SSDs")) searchQuery = "internal nvme ssd 1tb";
        else if (category.equalsIgnoreCase("Motherboards")) searchQuery = "gaming motherboard atx am5";
        else if (category.equalsIgnoreCase("RAM")) searchQuery = "ddr5 desktop ram 32gb";

        repository.fetchProductsFromAmazon(category, searchQuery, new ProductRepository.OnProductsFetchedListener() {
            @Override
            public void onSuccess(List<Product> products) {
                productList = products;
                ArrayList<String> names = new ArrayList<>();
                ArrayList<String> prices = new ArrayList<>();
                for (Product p : products) {
                    names.add(p.getName());
                    prices.add(String.valueOf(p.getPrice()));
                }
                adapter.updateData(names, prices);
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(GenericPartSelectionActivity.this, "Error fetching from Amazon: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void performSearch(String query) {
        String searchQuery = query + " " + category;
        repository.fetchProductsFromAmazon(category, searchQuery, new ProductRepository.OnProductsFetchedListener() {
            @Override
            public void onSuccess(List<Product> products) {
                productList = products;
                ArrayList<String> names = new ArrayList<>();
                ArrayList<String> prices = new ArrayList<>();
                for (Product p : products) {
                    names.add(p.getName());
                    prices.add(String.valueOf(p.getPrice()));
                }
                adapter.updateData(names, prices);
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(GenericPartSelectionActivity.this, "Search failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private Product findProductByName(String name) {
        for (Product p : productList) {
            if (p.getName().equals(name)) return p;
        }
        return null;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_search, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (query != null && !query.isEmpty()) {
                    performSearch(query);
                }
                return true;
            }
            @Override
            public boolean onQueryTextChange(String newText) {
                // We keep local filtering for quick feedback, but Submit does a deep search
                adapter.filter(newText);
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
