package com.coopbank.androidtencentnfi.fragments.Auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.coopbank.androidtencentnfi.R;
import com.coopbank.androidtencentnfi.fragments.LoadingGifFragment;
import com.coopbank.androidtencentnfi.screens.HomeActivity;

public class AuthSuccessFragment extends Fragment {

    private Button btnGoHome;

    public AuthSuccessFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_auth_all_set, container, false);

        btnGoHome = view.findViewById(R.id.btngohome);

        btnGoHome.setOnClickListener(v -> {
            // Show loading GIF
            LoadingGifFragment loadingFragment = new LoadingGifFragment();
            loadingFragment.setCancelable(false);
            loadingFragment.show(getParentFragmentManager(), "loading");

            // Delay 1 second before navigating
            new Handler().postDelayed(() -> {
                loadingFragment.dismiss();
                Intent intent = new Intent(getActivity(), HomeActivity.class);
                startActivity(intent);
                getActivity().finish();
            }, 1000); // 1-second delay
        });

        return view;
    }
}
