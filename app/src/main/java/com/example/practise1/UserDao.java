package com.example.practise1;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

@Dao
public interface UserDao {

    @Insert
    void insertUser(User user);

    @Query("SELECT * FROM users WHERE emailPhone = :emailPhone LIMIT 1")
    User getUser(String emailPhone);

    @Query("SELECT * FROM users WHERE emailPhone = :emailPhone AND password = :password LIMIT 1")
    User login(String emailPhone, String password);
}
