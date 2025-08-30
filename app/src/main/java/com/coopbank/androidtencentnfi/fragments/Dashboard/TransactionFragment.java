package com.coopbank.androidtencentnfi.fragments.Dashboard;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.coopbank.androidtencentnfi.R;
import com.coopbank.androidtencentnfi.models.Transaction;
import com.coopbank.androidtencentnfi.adapters.TransactionAdapter;

import java.util.ArrayList;
import java.util.List;


public class TransactionFragment extends Fragment {

    private RecyclerView recyclerView;
    private TransactionAdapter adapter;
    private List<Transaction> transactionList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_transaction, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recyclerViewTransactions);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        transactionList = generateDemoTransactions();
        adapter = new TransactionAdapter(getContext(), transactionList);
        recyclerView.setAdapter(adapter);
    }

    private List<Transaction> generateDemoTransactions() {
        List<Transaction> list = new ArrayList<>();

        list.add(new Transaction("2025-08-01", "Coffee Shop", "-$5.00", "Completed", "debit"));
        list.add(new Transaction("2025-08-02", "Salary", "+$2500.00", "Completed", "credit"));
        list.add(new Transaction("2025-08-03", "Electricity Bill", "-$120.50", "Pending", "debit"));
        list.add(new Transaction("2025-08-04", "Stock Dividend", "+$50.00", "Completed", "credit"));
        list.add(new Transaction("2025-08-05", "Grocery Store", "-$76.20", "Completed", "debit"));
        list.add(new Transaction("2025-08-06", "Gym Membership", "-$45.00", "Completed", "debit"));
        list.add(new Transaction("2025-08-07", "Freelance Payment", "+$600.00", "Completed", "credit"));

        return list;
    }
}
