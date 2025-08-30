package com.coopbank.androidtencentnfi.fragments.Auth;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.coopbank.androidtencentnfi.R;
import com.coopbank.androidtencentnfi.fragments.LoadingGifFragment;

public class AuthPhoneFragment extends Fragment {

    private Button btnNext;

    public AuthPhoneFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_auth_phone, container, false);

        btnNext = view.findViewById(R.id.btnContinue);

        btnNext.setOnClickListener(v -> {
            // Show loading GIF
            LoadingGifFragment loading = new LoadingGifFragment();
            loading.setCancelable(false); // prevent user from dismissing
            loading.show(getParentFragmentManager(), "loadingGif");

            // Wait 2 seconds before navigating
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                // Dismiss the loading dialog
                loading.dismiss();

                // Navigate to OTP fragment
                NavHostFragment.findNavController(AuthPhoneFragment.this)
                        .navigate(R.id.action_authPhoneFragment_to_authOtpFragment);

            }, 2000); // 2000ms = 2 seconds
        });

        return view;
    }
}
