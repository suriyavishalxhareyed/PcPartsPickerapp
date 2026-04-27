package com.suriya.pcpartspickerapp.otherparts;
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
import com.suriya.pcpartspickerapp.utils.AmazonAsinMapper;

import java.util.ArrayList;
import java.util.List;

public class ComponentVariantsActivity extends AppCompatActivity {

    private Button btnAddToCart;
    private VariantAdapter adapter;
    private String componentName;

    private final List<VariantModel> allVariants = new ArrayList<>();
    private final List<VariantModel> filteredList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_component_variants);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        componentName = getIntent().getStringExtra("COMPONENT_NAME");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(componentName);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        RecyclerView rvVariants = findViewById(R.id.rvVariants);
        rvVariants.setLayoutManager(new LinearLayoutManager(this));

        btnAddToCart = findViewById(R.id.btnAddToCart);
        btnAddToCart.setEnabled(false);

        if (allVariants.isEmpty()) {
            loadAllVariants();
        }
        filterByComponent("");

        adapter = new VariantAdapter(filteredList, anySelected ->
                btnAddToCart.setEnabled(anySelected));
        rvVariants.setAdapter(adapter);

        // ADD TO CART → shared CartItem + CartActivity
        btnAddToCart.setOnClickListener(v -> {
            boolean addedAny = false;

            for (VariantModel vm : filteredList) {
                if (vm.isSelected() && vm.getQuantity() > 0) {
                    String priceStr = String.valueOf(vm.getPrice());
                    
                    AmazonAsinMapper.AmazonInfo info = AmazonAsinMapper.getInfo(vm.getName());
                    if (info != null) {
                        CartItem.add(vm.getName(), priceStr, vm.getQuantity(), info.url, info.asin);
                    } else {
                        CartItem.add(vm.getName(), priceStr, vm.getQuantity());
                    }

                    vm.setQuantity(0);
                    vm.setSelected(false);
                    addedAny = true;
                }
            }

            if (!addedAny) {
                Toast.makeText(this, "Select items first", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Items added to cart", Toast.LENGTH_SHORT).show();
            adapter.notifyDataSetChanged();
            startActivity(new Intent(this, CartActivity.class));
            finish();
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // inflate your menu
        getMenuInflater().inflate(R.menu.menu_variants_search, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterByComponent(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterByComponent(newText);
                return true;
            }
        });

        return true;
    }

    private void filterByComponent(String q) {
        filteredList.clear();
        String query = q == null ? "" : q.toLowerCase();
        for (VariantModel v : allVariants) {
            if (v.getComponentType().equals(componentName) &&
                    v.getName().toLowerCase().contains(query)) {
                filteredList.add(v);
            }
        }
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    private void addVariant(String component, String name, int price) {
        allVariants.add(new VariantModel(name, price, component));
    }

    private void loadAllVariants() {
        // MONITOR
        addVariant("Monitor","Dell 24 Plus Monitor - S2425HSM",11000);
        addVariant("Monitor","Dell 24 200Hz Monitor - SE2425HG",10500);
        addVariant("Monitor","Dell Pro 24 Plus Monitor - P2425H",13799);
        addVariant("Monitor","Dell 27 Plus QHD USB-C Monitor",23249);
        addVariant("Monitor","LG Ultragear 27\" Full HD",14326);
        addVariant("Monitor","Samsung Odyssey G5 32\"",24499);
        addVariant("Monitor","Acer Nitro VG270U X1",14999);
        addVariant("Monitor","LG 24G411A 24\"",8499);
        addVariant("Monitor","AOC 24G42E 24\"",8499);
        addVariant("Monitor","BenQ GW2790Q 27\"",14990);

        // MOUSE
        addVariant("Mouse","Logitech G304 Wireless",2499);
        addVariant("Mouse","Logitech MX Master 3S",9999);
        addVariant("Mouse","Razer DeathAdder Essential",1799);
        addVariant("Mouse","SteelSeries Rival 3",2299);
        addVariant("Mouse","Redragon M711 Cobra",1899);
        addVariant("Mouse","Corsair Harpoon RGB",2499);
        addVariant("Mouse","HP X500 Wired Mouse",499);
        addVariant("Mouse","Dell WM126 Wireless",1199);
        addVariant("Mouse","Logitech Pebble M350",1599);
        addVariant("Mouse","Asus TUF M3 Gaming",1999);

        // KEYBOARD
        addVariant("Keyboard","Keychron K2 Mechanical",8999);
        addVariant("Keyboard","Keychron K8 Wireless",10499);
        addVariant("Keyboard","Corsair K55 RGB",3299);
        addVariant("Keyboard","Corsair K70 RGB",15999);
        addVariant("Keyboard","Logitech G413",6999);
        addVariant("Keyboard","HyperX Alloy Origins",10999);
        addVariant("Keyboard","Redragon K552 Kumara",2999);
        addVariant("Keyboard","Royal Kludge RK61",4499);
        addVariant("Keyboard","Ducky One 2 Mini",12999);
        addVariant("Keyboard","HP GK320 Mechanical",2499);

        // COMPUTER CASE
        addVariant("Computer Case","NZXT H510 Mid Tower",6999);
        addVariant("Computer Case","NZXT H5 Flow",10999);
        addVariant("Computer Case","Corsair 4000D Airflow",9499);
        addVariant("Computer Case","Corsair 5000D",14999);
        addVariant("Computer Case","Cooler Master NR400",6499);
        addVariant("Computer Case","Lian Li Lancool 215",8999);
        addVariant("Computer Case","Fractal Meshify C",12999);
        addVariant("Computer Case","Antec NX290",4299);
        addVariant("Computer Case","Phanteks P400A",8499);
        addVariant("Computer Case","Zebronics Zeb-Woodan",3799);
    }
}

