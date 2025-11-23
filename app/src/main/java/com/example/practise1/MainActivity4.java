package com.example.practise1;


import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


import java.util.Calendar;


public class MainActivity4 extends AppCompatActivity {


    LinearLayout categorySelector;
    ImageView selectedCategoryIcon;
    TextView selectedCategoryText, dateText;
    EditText amountInput, noteInput;
    Button saveExpenseBtn;
    ImageView backBtn;


    AppDatabase db;
    int selectedIconRes = R.drawable.ic_others; // default
    String selectedCategoryName = "Others";


    int loggedInUserId = -1; // must be passed in Intent


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main4);


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.addExpenseRoot), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        db = AppDatabase.getInstance(this);


        // Bind
        categorySelector = findViewById(R.id.categorySelector);
        selectedCategoryIcon = findViewById(R.id.selectedCategoryIcon);
        selectedCategoryText = findViewById(R.id.selectedCategoryText);
        amountInput = findViewById(R.id.amountInput);
        noteInput = findViewById(R.id.noteInput);
        saveExpenseBtn = findViewById(R.id.saveExpenseBtn);
        dateText = findViewById(R.id.dateText);
        backBtn = findViewById(R.id.backBtn);


        // Get logged in user id passed by caller
        Intent i = getIntent();
        if (i != null && i.hasExtra("extra_user_id")) {
            loggedInUserId = i.getIntExtra("extra_user_id", -1);
        }


        // Category select: open CategoryActivity for result
        categorySelector.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity4.this, CategoryActivity.class);
            startActivityForResult(intent, 1001);
        });


        // Date picker
        dateText.setOnClickListener(v -> {
            final Calendar c = Calendar.getInstance();
            int y = c.get(Calendar.YEAR), m = c.get(Calendar.MONTH), d = c.get(Calendar.DAY_OF_MONTH);
            DatePickerDialog dp = new DatePickerDialog(MainActivity4.this,
                    (view, year, month, dayOfMonth) -> {
                        // simple date format: YYYY-MM-DD
                        String ds = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                        dateText.setText(ds);
                    }, y, m, d);
            dp.show();
        });


        // Back
        backBtn.setOnClickListener(v -> finish());


        // Save expense
        saveExpenseBtn.setOnClickListener(v -> {
            if (loggedInUserId == -1) {
                Toast.makeText(this, "No logged in user found", Toast.LENGTH_SHORT).show();
                return;
            }
            String amountStr = amountInput.getText().toString().trim();
            String dateStr = dateText.getText().toString().trim();
            String noteStr = noteInput.getText().toString().trim();

            if (amountStr.isEmpty() || dateStr.isEmpty()) {
                Toast.makeText(this, "Please enter amount and date", Toast.LENGTH_SHORT).show();
                return;
            }

            // Parse number safely
            double amountValue;
            try {
                amountValue = Double.parseDouble(amountStr);
            } catch (NumberFormatException ex) {
                Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
                return;
            }

            // treat as expense (store negative value as String here to avoid changing DB schema)
            String displayAmount = (amountValue <= 0) ? String.valueOf(amountValue) : ("-" + amountValue);

            // Use title and note separately in DB if later you want
            String title = selectedCategoryName;
            String combinedTitle = title + (noteStr.isEmpty() ? "" : " - " + noteStr);

            Transaction tx = new Transaction(loggedInUserId, combinedTitle,
                    dateStr, displayAmount, "EXPENSE", selectedIconRes);

            AppDatabase.databaseWriteExecutor.execute(() -> {
                db.transactionDao().insertTransaction(tx);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Expense added.", Toast.LENGTH_SHORT).show();
                    finish();
                });
            });
        });

    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001 && resultCode == RESULT_OK && data != null) {
            String name = data.getStringExtra("selected_category_name");
            int icon = data.getIntExtra("selected_category_icon", R.drawable.ic_others);
            if (name != null) selectedCategoryName = name;
            selectedIconRes = icon;
            selectedCategoryText.setText(selectedCategoryName);
            selectedCategoryIcon.setImageResource(selectedIconRes);
        }
    }
}
