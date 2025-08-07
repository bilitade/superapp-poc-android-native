package com.coopbank.androidtencentnfi.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.coopbank.androidtencentnfi.R;
import com.coopbank.androidtencentnfi.models.Transaction;

import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private final List<Transaction> transactions;
    private final Context context;

    public TransactionAdapter(Context context, List<Transaction> transactions) {
        this.transactions = transactions;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction tx = transactions.get(position);

        holder.tvDate.setText(tx.getDate());
        holder.tvDescription.setText(tx.getDescription());
        holder.tvStatus.setText(tx.getStatus());
        holder.tvAmount.setText(tx.getAmount());

        // Color amount red or green depending on debit/credit
        if (tx.getType().equalsIgnoreCase("debit")) {
            holder.tvAmount.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
        } else {
            holder.tvAmount.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        }
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvDescription, tvAmount, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvTransactionDate);
            tvDescription = itemView.findViewById(R.id.tvTransactionDescription);
            tvAmount = itemView.findViewById(R.id.tvTransactionAmount);
            tvStatus = itemView.findViewById(R.id.tvTransactionStatus);
        }
    }
}
