package com.example.masrofi;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.masrofi.databinding.ActivityExpensesBinding;

public class ExpensesActivity extends AppCompatActivity {

    private ActivityExpensesBinding binding;
    private MyViewModel viewModel;
    private int categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityExpensesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        categoryId = getIntent().getIntExtra("category_id", -1);
        String categoryName = getIntent().getStringExtra("category_name");

        binding.tvCategoryTitleHeader.setText(getString(R.string.expenses_title_prefix) +" "+ categoryName);
        binding.btnBack.setOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(MyViewModel.class);

        ExpenseAdapter adapter = new ExpenseAdapter(new ExpenseAdapter.ExpenseDiff(), expense -> {
            new AlertDialog.Builder(ExpensesActivity.this)
                    .setTitle(R.string.delete_dialog_title)
                    .setMessage(R.string.delete_expense_msg)
                    .setPositiveButton(R.string.dialog_yes, (dialog, which) -> {
                        viewModel.deleteExpense(expense);
                    })
                    .setNegativeButton(R.string.dialog_no, null)
                    .show();
        });

        binding.rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        binding.rvExpenses.setAdapter(adapter);

        viewModel.getByCategory(categoryId).observe(this, adapter::submitList);

        binding.btnAddExpense.setOnClickListener(v -> {
            String desc = binding.etExpenseDesc.getText().toString().trim();
            String amountStr = binding.etExpenseAmount.getText().toString().trim();

            if (categoryId <= 0) {
                Toast.makeText(this, "خطأ: تصنيف غير موجود", Toast.LENGTH_SHORT).show();
                return;
            }

            if (TextUtils.isEmpty(desc)) {
                binding.etExpenseDesc.setError("أدخل وصف المصروف");
                binding.etExpenseDesc.requestFocus();
                return;
            }

            if (TextUtils.isDigitsOnly(desc)) {
                binding.etExpenseDesc.setError("الوصف لا يمكن أن يكون أرقاماً فقط");
                binding.etExpenseDesc.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(amountStr)) {
                binding.etExpenseAmount.setError("أدخل المبلغ");
                binding.etExpenseAmount.requestFocus();
                return;
            }

            try {
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    binding.etExpenseAmount.setError("يجب أن يكون المبلغ أكبر من 0");
                    binding.etExpenseAmount.requestFocus();
                    return;
                }

                long now = System.currentTimeMillis();
                viewModel.insertExpense(new Expense(categoryId, desc, amount, now));
                binding.etExpenseDesc.setText("");
                binding.etExpenseAmount.setText("");

            } catch (NumberFormatException e) {
                binding.etExpenseAmount.setError("أدخل رقماً صحيحاً");
                binding.etExpenseAmount.requestFocus();
            }
        });


    }
}
