package com.example.masrofi;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.masrofi.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private MyViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(MyViewModel.class);

        CategoryAdapter adapter = new CategoryAdapter(new CategoryAdapter.CategoryDiff(), new CategoryAdapter.OnCategoryClickListener() {
            @Override
            public void onCategoryClick(CategoryTotal category) {
                Intent intent = new Intent(MainActivity.this, ExpensesActivity.class);
                intent.putExtra("category_id", category.id);
                intent.putExtra("category_name", category.name);
                startActivity(intent);
            }

            @Override
            public void onCategoryLongClick(CategoryTotal category) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle(R.string.delete_dialog_title)
                        .setMessage(R.string.delete_category_msg)
                        .setPositiveButton(R.string.dialog_yes, (dialog, which) -> {
                            Category toDelete = new Category(category.name, category.budget);
                            toDelete.setId(category.id);
                            viewModel.deleteCategory(toDelete);
                        })
                        .setNegativeButton(R.string.dialog_no, null)
                        .show();
            }
        });

        binding.rvCategories.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCategories.setAdapter(adapter);

        viewModel.getCategoriesWithTotal().observe(this, adapter::submitList);

        viewModel.getAllExpensesTotal().observe(this, total -> {
            double grandTotal = (total != null) ? total : 0.0;
            binding.tvTotalAllExpenses.setText(getString(R.string.total_prefix) + " " + grandTotal);
        });

        binding.btnAddCategory.setOnClickListener(v -> {
            String name = binding.etCategoryName.getText().toString().trim();
            String budgetStr = binding.etCategoryBudget.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                binding.etCategoryName.setError("أدخل اسم التصنيف");
                binding.etCategoryName.requestFocus();
                return;
            }

            if (TextUtils.isDigitsOnly(name)) {
                binding.etCategoryName.setError("اسم التصنيف لا يمكن أن يكون أرقاماً فقط");
                binding.etCategoryName.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(budgetStr)) {
                binding.etCategoryBudget.setError("أدخل الميزانية");
                binding.etCategoryBudget.requestFocus();
                return;
            }

            try {
                double budget = Double.parseDouble(budgetStr);
                if (budget <= 0) {
                    binding.etCategoryBudget.setError("يجب أن تكون الميزانية أكبر من 0");
                    binding.etCategoryBudget.requestFocus();
                    return;
                }

                viewModel.insertCategory(new Category(name, budget));
                binding.etCategoryName.setText("");
                binding.etCategoryBudget.setText("");

            } catch (NumberFormatException e) {
                binding.etCategoryBudget.setError("أدخل رقماً صحيحاً");
                binding.etCategoryBudget.requestFocus();
            }
        });


    }
}
