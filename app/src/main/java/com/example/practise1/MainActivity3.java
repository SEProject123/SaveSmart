package com.example.practise1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity3 extends AppCompatActivity {

    RecyclerView recycler;
    TransactionAdapter adapter;
    List<Transaction> items;

    AppDatabase db;
    int loggedInUserId = -1;

    // Balance UI fields
    TextView totalBalance, incomeValue, expenseValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main3);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main3), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = AppDatabase.getInstance(this);

        // Receive user id from login
        if (getIntent().hasExtra("extra_user_id")) {
            loggedInUserId = getIntent().getIntExtra("extra_user_id", -1);
        }

        // Bind UI
        totalBalance = findViewById(R.id.totalBalance);
        incomeValue = findViewById(R.id.incomeValue);
        expenseValue = findViewById(R.id.expenseValue);

        recycler = findViewById(R.id.transactionsRecycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        items = new ArrayList<>();
        adapter = new TransactionAdapter(this, items);
        recycler.setAdapter(adapter);

        // Load first time
        loadTransactions();
        loadBalanceSummary();

        // Add Expense
        ImageView addExpense = findViewById(R.id.addExpense);
        addExpense.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity3.this, MainActivity4.class);
            intent.putExtra("extra_user_id", loggedInUserId);
            startActivity(intent);
        });

        // Add Income
        ImageView addIncome = findViewById(R.id.addIncome);
        addIncome.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity3.this, MainActivity5.class);
            intent.putExtra("extra_user_id", loggedInUserId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTransactions();
        loadBalanceSummary();  // refresh totals each time user returns
    }

    private void loadTransactions() {
        if (loggedInUserId == -1) return;

        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Transaction> txs = db.transactionDao().getTransactionsForUser(loggedInUserId);
            runOnUiThread(() -> {
                items.clear();
                if (txs != null) items.addAll(txs);
                adapter.notifyDataSetChanged();
            });
        });
    }

    private void loadBalanceSummary() {
        if (loggedInUserId == -1) return;

        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Transaction> txs = db.transactionDao().getTransactionsForUser(loggedInUserId);

            double totalIncome = 0;
            double totalExpense = 0;

            if (txs != null) {
                for (Transaction t : txs) {
                    String amtStr = t.getAmount().replace("৳", "").replace(",", "").trim();

                    double amountValue = 0;
                    try { amountValue = Double.parseDouble(amtStr); }
                    catch (Exception ignored) {}

                    if (t.getType().equals("INCOME")) {
                        totalIncome += amountValue;
                    } else if (t.getType().equals("EXPENSE")) {
                        totalExpense += Math.abs(amountValue);
                    }
                }
            }

            final double finalIncome = totalIncome;
            final double finalExpense = totalExpense;
            final double finalBalance = finalIncome - finalExpense;

            runOnUiThread(() -> {
                incomeValue.setText("+৳" + String.format("%.2f", finalIncome));
                expenseValue.setText("-৳" + String.format("%.2f", finalExpense));
                totalBalance.setText("৳" + String.format("%.2f", finalBalance));
            });
        });
    }
}
