package com.example.masrofi;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.masrofi.databinding.ItemCategoryBinding;

public class CategoryAdapter extends ListAdapter<CategoryTotal, CategoryAdapter.CategoryViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(CategoryTotal category);
        void onCategoryLongClick(CategoryTotal category);
    }

    private final OnCategoryClickListener listener;

    public CategoryAdapter(@NonNull DiffUtil.ItemCallback<CategoryTotal> diffCallback, OnCategoryClickListener listener) {
        super(diffCallback);
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return CategoryViewHolder.create(parent);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        CategoryTotal current = getItem(position);
        holder.bind(current, listener);
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final ItemCategoryBinding binding;

        private CategoryViewHolder(ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CategoryTotal item, OnCategoryClickListener listener) {
            Context context = itemView.getContext();
            binding.tvCategoryName.setText(item.name);

            String totalText = String.valueOf(item.total);
            String budgetText = " / " + item.budget;
            String fullText = totalText + budgetText;

            int blueColor = ContextCompat.getColor(context, R.color.queen_blue);
            int statusColor = (item.total > item.budget)
                    ? ContextCompat.getColor(context, R.color.red)
                    : android.graphics.Color.parseColor("#2E7D32");

            android.text.SpannableString spannable = new android.text.SpannableString(fullText);
            spannable.setSpan(new android.text.style.ForegroundColorSpan(statusColor), 0, totalText.length(), 0);
            spannable.setSpan(new android.text.style.ForegroundColorSpan(blueColor), totalText.length(), fullText.length(), 0);

            binding.tvCategoryRatio.setText(spannable);

            int progress = item.budget > 0 ? (int) ((item.total / item.budget) * 100) : 0;
            binding.pbBudgetProgress.setProgress(Math.min(progress, 100));
            binding.pbBudgetProgress.setProgressTintList(ColorStateList.valueOf(statusColor));

            itemView.setOnClickListener(v -> listener.onCategoryClick(item));
            itemView.setOnLongClickListener(v -> {
                listener.onCategoryLongClick(item);
                return true;
            });
        }


        static CategoryViewHolder create(ViewGroup parent) {
            ItemCategoryBinding binding = ItemCategoryBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new CategoryViewHolder(binding);
        }
    }

    static class CategoryDiff extends DiffUtil.ItemCallback<CategoryTotal> {
        @Override
        public boolean areItemsTheSame(@NonNull CategoryTotal oldItem, @NonNull CategoryTotal newItem) {
            return oldItem.id == newItem.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull CategoryTotal oldItem, @NonNull CategoryTotal newItem) {
            return oldItem.name.equals(newItem.name)
                    && oldItem.budget == newItem.budget
                    && oldItem.total == newItem.total;
        }
    }
}
