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
import com.coopbank.androidtencentnfi.adapters.NotificationAdapter;
import com.coopbank.androidtencentnfi.models.Notification;

import java.util.ArrayList;
import java.util.List;

public class NotificationFragment extends Fragment {

    private RecyclerView recyclerView;
    private NotificationAdapter adapter;
    private List<Notification> notifications;

    public NotificationFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_notification, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewNotifications);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Prepare dummy data
        notifications = new ArrayList<>();
        notifications.add(new Notification("Welcome!", "Thanks for installing our app.", "Just now"));
        notifications.add(new Notification("Promo", "Get 20% off on your next transaction.", "2 hours ago"));
        notifications.add(new Notification("Alert", "Your balance is low.", "Yesterday"));
        notifications.add(new Notification("Update", "New features added in version 1.2.", "3 days ago"));

        adapter = new NotificationAdapter(notifications);
        recyclerView.setAdapter(adapter);

        return view;
    }
}
