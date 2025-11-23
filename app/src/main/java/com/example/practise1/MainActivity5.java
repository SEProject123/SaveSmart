package com.example.practise1;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;

public class MainActivity5 extends AppCompatActivity {

    LinearLayout categorySelector;
    ImageView selectedCategoryIcon, backBtn;
    TextView selectedCategoryText, dateText;
    EditText amountInput, noteInput;
    Button saveIncomeBtn;

    AppDatabase db;
    int selectedIconRes = R.drawable.ic_others;
    String selectedCategoryName = "Others";

    int loggedInUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main5);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.addIncomeRoot), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = AppDatabase.getInstance(this);

        categorySelector = findViewById(R.id.categorySelector);
        selectedCategoryIcon = findViewById(R.id.selectedCategoryIcon);
        selectedCategoryText = findViewById(R.id.selectedCategoryText);
        amountInput = findViewById(R.id.amountInput);
        noteInput = findViewById(R.id.noteInput);
        dateText = findViewById(R.id.dateText);
        saveIncomeBtn = findViewById(R.id.saveIncomeBtn);
        backBtn = findViewById(R.id.backBtn);

        // Get logged user
        Intent i = getIntent();
        if (i != null && i.hasExtra("extra_user_id")) {
            loggedInUserId = i.getIntExtra("extra_user_id", -1);
        }

        // Category select
        categorySelector.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity5.this, CategoryActivity.class);
            startActivityForResult(intent, 2001);
        });

        // Date picker
        dateText.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            int y = c.get(Calendar.YEAR), m = c.get(Calendar.MONTH), d = c.get(Calendar.DAY_OF_MONTH);

            new DatePickerDialog(MainActivity5.this, (view, year, month, day) -> {
                String ds = String.format("%04d-%02d-%02d", year, month + 1, day);
                dateText.setText(ds);
            }, y, m, d).show();
        });

        // Back
        backBtn.setOnClickListener(v -> finish());

        // Save income
        saveIncomeBtn.setOnClickListener(v -> {
            if (loggedInUserId == -1) {
                Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                return;
            }

            String amountStr = amountInput.getText().toString().trim();
            String dateStr = dateText.getText().toString().trim();
            String noteStr = noteInput.getText().toString().trim();

            if (amountStr.isEmpty() || dateStr.isEmpty()) {
                Toast.makeText(this, "Enter amount & date", Toast.LENGTH_SHORT).show();
                return;
            }

            double value;
            try {
                value = Double.parseDouble(amountStr);
            } catch (Exception e) {
                Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
                return;
            }

            String displayAmount = "+" + value;

            String title = selectedCategoryName;
            String combinedTitle = title + (noteStr.isEmpty() ? "" : " - " + noteStr);

            Transaction tx = new Transaction(
                    loggedInUserId,
                    combinedTitle,
                    dateStr,
                    displayAmount,
                    "INCOME",
                    selectedIconRes
            );

            AppDatabase.databaseWriteExecutor.execute(() -> {
                db.transactionDao().insertTransaction(tx);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Income added.", Toast.LENGTH_SHORT).show();
                    finish();
                });
            });
        });
    }

    @Override
    protected void onActivityResult(int rq, int rc, Intent data) {
        super.onActivityResult(rq, rc, data);

        if (rq == 2001 && rc == RESULT_OK && data != null) {
            selectedCategoryName = data.getStringExtra("selected_category_name");
            selectedIconRes = data.getIntExtra("selected_category_icon", R.drawable.ic_others);

            selectedCategoryText.setText(selectedCategoryName);
            selectedCategoryIcon.setImageResource(selectedIconRes);
        }
    }
}
