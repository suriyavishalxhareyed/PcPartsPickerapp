package com.suriya.pcpartspickerapp.browse;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suriya.pcpartspickerapp.R;

import java.util.ArrayList;

public class CategoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        Toolbar toolbar = findViewById(R.id.toolbarCategory);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Select Category");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        RecyclerView recyclerView = findViewById(R.id.rvCategories);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        ArrayList<String> categories = new ArrayList<>();
        categories.add("CPUs");
        categories.add("GPUs");
        categories.add("Motherboards");
        categories.add("RAM");
        categories.add("SSDs");
        categories.add("Monitor");
        categories.add("Mouse");
        categories.add("Keyboard");
        categories.add("Computer Case");

        CategoryAdapter adapter = new CategoryAdapter(categories, category -> {
            Intent intent = new Intent(CategoryActivity.this, ProductListActivity.class);
            intent.putExtra("CATEGORY", category);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
    }
}
