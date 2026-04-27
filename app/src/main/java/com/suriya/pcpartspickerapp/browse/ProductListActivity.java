package com.suriya.pcpartspickerapp.browse;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import androidx.appcompat.widget.SearchView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suriya.pcpartspickerapp.R;
import com.suriya.pcpartspickerapp.model.Product;
import com.suriya.pcpartspickerapp.repository.ProductRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductListActivity extends AppCompatActivity {

    private RecyclerView rvProducts;
    private ProgressBar progressBar;
    private ProductRepository repository;

    /** Maps each app category name to a targeted Amazon search keyword */
    private static final Map<String, String> CATEGORY_SEARCH_QUERIES = new HashMap<>();
    static {
        CATEGORY_SEARCH_QUERIES.put("CPUs",          "desktop processor intel amd -laptop");
        CATEGORY_SEARCH_QUERIES.put("GPUs",          "gaming graphics card nvidia amd");
        CATEGORY_SEARCH_QUERIES.put("RAM",           "ddr5 desktop ram 32gb");
        CATEGORY_SEARCH_QUERIES.put("SSDs",          "internal nvme ssd 1tb");
        CATEGORY_SEARCH_QUERIES.put("Motherboards",  "gaming motherboard atx am5 lga1700");
        CATEGORY_SEARCH_QUERIES.put("Monitor",       "gaming monitor 144hz 1080p");
        CATEGORY_SEARCH_QUERIES.put("Mouse",         "gaming mouse wired");
        CATEGORY_SEARCH_QUERIES.put("Keyboard",      "mechanical gaming keyboard");
        CATEGORY_SEARCH_QUERIES.put("Computer Case", "atx mid tower pc case");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        String category = getIntent().getStringExtra("CATEGORY");

        Toolbar toolbar = findViewById(R.id.toolbarProductList);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(category != null ? category : "Products");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvProducts = findViewById(R.id.rvProducts);
        progressBar = findViewById(R.id.progressBar);
        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        repository = new ProductRepository();

        SearchView searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (query != null && !query.isEmpty()) {
                    searchParts(query);
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });

        if (category != null && !category.isEmpty()) {
            loadProducts(category);
        } else {
            Toast.makeText(this, "No category specified", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadProducts(String category) {
        progressBar.setVisibility(View.VISIBLE);

        String searchQuery = CATEGORY_SEARCH_QUERIES.getOrDefault(category,
                category.toLowerCase() + " pc parts");

        repository.fetchProductsFromAmazon(category, searchQuery,
                new ProductRepository.OnProductsFetchedListener() {
                    @Override
                    public void onSuccess(List<Product> products) {
                        progressBar.setVisibility(View.GONE);
                        if (products != null && !products.isEmpty()) {
                            ProductAdapter adapter = new ProductAdapter(ProductListActivity.this, products);
                            rvProducts.setAdapter(adapter);
                        } else {
                            Toast.makeText(ProductListActivity.this,
                                    "No products found for " + category, Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(Exception e) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(ProductListActivity.this,
                                "Failed to load: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void searchParts(String query) {
        String category = getIntent().getStringExtra("CATEGORY");
        progressBar.setVisibility(View.VISIBLE);

        // 🔥 Fix: Combine user query with category to prevent cross-category results
        String refinedQuery = query;
        if (category != null && !category.isEmpty()) {
            refinedQuery = query + " " + category;
        }

        repository.fetchProductsFromAmazon(category != null ? category : "Search", refinedQuery,
                new ProductRepository.OnProductsFetchedListener() {
                    @Override
                    public void onSuccess(List<Product> products) {
                        progressBar.setVisibility(View.GONE);
                        if (products != null && !products.isEmpty()) {
                            ProductAdapter adapter = new ProductAdapter(ProductListActivity.this, products);
                            rvProducts.setAdapter(adapter);
                        } else {
                            Toast.makeText(ProductListActivity.this,
                                    "No products found for " + query, Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(Exception e) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(ProductListActivity.this,
                                "Search failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_product_list, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_cart) {
            android.content.Intent intent = new android.content.Intent(this, com.suriya.pcpartspickerapp.cart.CartActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
