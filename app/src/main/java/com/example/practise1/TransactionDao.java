package com.example.practise1;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface TransactionDao {

    @Insert
    void insertTransaction(Transaction tx);

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY id DESC")
    List<Transaction> getTransactionsForUser(int userId);

    @Query("DELETE FROM transactions WHERE id = :id")
    void deleteTransaction(int id);
}
