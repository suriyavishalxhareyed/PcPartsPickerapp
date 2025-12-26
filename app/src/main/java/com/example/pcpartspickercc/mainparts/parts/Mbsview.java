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

public class Mbsview extends AppCompatActivity {

    private MBAdapter mbAdapter;
    private ArrayList<String> mbNames;
    private ArrayList<String> mbPrices;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.mbcategories);

        Toolbar toolbar = findViewById(R.id.toolbarmb);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Motherboards");

        RecyclerView rv = findViewById(R.id.recyclerViewmb);
        rv.setLayoutManager(new LinearLayoutManager(this));

        mbNames = new ArrayList<>();
        mbNames.add("ASUS ROG Strix Z790-E");
        mbNames.add("ASUS TUF Gaming B760");
        mbNames.add("MSI MAG B650 Tomahawk");
        mbNames.add("Gigabyte B550 Aorus Elite");
        mbNames.add("ASRock B450M Pro4");

        mbPrices = new ArrayList<>();
        mbPrices.add("28000");
        mbPrices.add("18000");
        mbPrices.add("20000");
        mbPrices.add("15000");
        mbPrices.add("9000");

        mbAdapter = new MBAdapter(mbNames, mbPrices);
        rv.setAdapter(mbAdapter);
        Button btnViewCart  = findViewById(R.id.btnViewCartMb);
        Button btnAddToCart = findViewById(R.id.btnAddToCartMb);

        btnViewCart.setOnClickListener(v ->
                startActivity(new Intent(Mbsview.this, CartActivity.class)));

        btnAddToCart.setOnClickListener(v -> {
            // read selections from adapter
            HashMap<String, Integer> map = mbAdapter.getSelectedMap();
            for (int i = 0; i < mbNames.size(); i++) {
                String name  = mbNames.get(i);
                String price = mbPrices.get(i);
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
                mbAdapter.filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                mbAdapter.filter(newText);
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

