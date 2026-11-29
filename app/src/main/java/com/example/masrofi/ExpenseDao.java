package com.example.masrofi;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Database;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ExpenseDao {

    @Insert
    void insertExpense(Expense expense);

    @Delete
    void deleteExpense(Expense expense);

    @Query("SELECT * FROM expenses WHERE category_id = :categoryId ORDER BY createdAt DESC")
    LiveData<List<Expense>> getByCategory(int categoryId);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expenses")
    LiveData<Double> getAllExpensesTotal();
}
