package com.example.masrofi;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

public class MyRepository{

    private CategoryDao categoryDao;
    private   ExpenseDao expenseDao;
    //LiveData

    MyRepository(Application application) {
        ExpenseDatabase db = ExpenseDatabase.getDatabase(application);
        categoryDao = db.categoryDao();
        expenseDao = db.expenseDao();
        //LiveData
    }
    void insertCategory(Category category){
      ExpenseDatabase.databaseWriteExecutor.execute(() -> {
          categoryDao.insertCategory(category);
      });
    }

    void deleteCategory(Category category){
      ExpenseDatabase.databaseWriteExecutor.execute(() -> {
          categoryDao.deleteCategory(category);
      });
    }


    LiveData<List<CategoryTotal>> getCategoriesWithTotal(){
        return categoryDao.getCategoriesWithTotal();
    }

    void insertExpense(Expense expense){
       ExpenseDatabase.databaseWriteExecutor.execute(() -> {
           expenseDao.insertExpense(expense);
       });
    }

    void deleteExpense(Expense expense){
      ExpenseDatabase.databaseWriteExecutor.execute(() -> {
          expenseDao.deleteExpense(expense);
      });
    }


    LiveData<List<Expense>> getByCategory(int categoryId){
        return expenseDao.getByCategory(categoryId);
    }

    LiveData<Double> getAllExpensesTotal(){
      return expenseDao.getAllExpensesTotal();
    }



}
