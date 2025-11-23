package com.example.practise1;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "transactions")
public class Transaction {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int userId;          // FK to User.id
    private String title;        // category or description
    private String date;         // store as simple string (e.g. "2025-11-22")
    private String amount;       // formatted for UI like "-৳300.00" or "+৳250.00"
    private String type;         // "EXPENSE" or "INCOME"
    private int iconResId;       // drawable resource id

    public Transaction(int userId, String title, String date, String amount, String type, int iconResId) {
        this.userId = userId;
        this.title = title;
        this.date = date;
        this.amount = amount;
        this.type = type;
        this.iconResId = iconResId;
    }

    // getters / setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getAmount() { return amount; }
    public String getType() { return type; }
    public int getIconResId() { return iconResId; }
}
