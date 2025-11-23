package com.example.practise1;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ListView;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class CategoryActivity extends AppCompatActivity {

    ListView listView;
    ArrayList<Category> categories;
    CategoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);

        listView = findViewById(R.id.categoryListView);

        categories = new ArrayList<>();

        // Add default categories (use your drawable resource names)
        categories.add(new Category(R.drawable.ic_salary, "Salary"));
        categories.add(new Category(R.drawable.ic_grocery, "Grocery - Shopping"));
        categories.add(new Category(R.drawable.ic_food, "Food"));
        categories.add(new Category(R.drawable.ic_freelance, "Freelancing"));
        categories.add(new Category(R.drawable.ic_gift, "Gifts"));
        categories.add(new Category(R.drawable.ic_utility, "Utilities"));
        categories.add(new Category(R.drawable.ic_transport, "Transportation"));
        categories.add(new Category(R.drawable.ic_others, "Others"));

        adapter = new CategoryAdapter(this, categories);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Category selected = categories.get(position);

            // Return selected category to caller
            Intent result = new Intent();
            result.putExtra("selected_category_name", selected.getTitle());
            result.putExtra("selected_category_icon", selected.getIcon());
            setResult(Activity.RESULT_OK, result);
            finish();
        });
    }
}
