package com.example.practise1;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String emailPhone;

    private String password;

    public User(String emailPhone, String password) {
        this.emailPhone = emailPhone;
        this.password = password;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) { this.id = id; }

    public String getEmailPhone() {
        return emailPhone;
    }

    public String getPassword() {
        return password;
    }
}
