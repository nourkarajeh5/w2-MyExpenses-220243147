package com.example.masrofi;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.masrofi.databinding.ItemExpenseBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ExpenseAdapter extends ListAdapter<Expense, ExpenseAdapter.ExpenseViewHolder> {

    public interface OnExpenseLongClickListener {
        void onExpenseLongClick(Expense expense);
    }

    private final OnExpenseLongClickListener listener;

    public ExpenseAdapter(@NonNull DiffUtil.ItemCallback<Expense> diffCallback, OnExpenseLongClickListener listener) {
        super(diffCallback);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return ExpenseViewHolder.create(parent);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense current = getItem(position);
        holder.bind(current, listener);
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        private final ItemExpenseBinding binding;

        private ExpenseViewHolder(ItemExpenseBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Expense expense, OnExpenseLongClickListener listener) {
            binding.tvExpenseDesc.setText(expense.getTitle());
            binding.tvExpenseAmount.setText(String.valueOf(expense.getAmount()));

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());
            binding.tvExpenseDate.setText(sdf.format(new Date(expense.getCreatedAt())));

            itemView.setOnLongClickListener(v -> {
                listener.onExpenseLongClick(expense);
                return true;
            });
        }

        static ExpenseViewHolder create(ViewGroup parent) {
            ItemExpenseBinding binding = ItemExpenseBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new ExpenseViewHolder(binding);
        }
    }

    static class ExpenseDiff extends DiffUtil.ItemCallback<Expense> {
        @Override
        public boolean areItemsTheSame(@NonNull Expense oldItem, @NonNull Expense newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Expense oldItem, @NonNull Expense newItem) {
            return oldItem.getTitle().equals(newItem.getTitle())
                    && oldItem.getAmount() == newItem.getAmount()
                    && oldItem.getCreatedAt() == newItem.getCreatedAt();
        }
    }
}
