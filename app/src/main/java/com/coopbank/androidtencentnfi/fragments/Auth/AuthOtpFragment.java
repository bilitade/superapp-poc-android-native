package com.coopbank.androidtencentnfi.fragments.Auth;

import android.os.Bundle;
import android.os.Handler;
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

public class AuthOtpFragment extends Fragment {

    private Button btnVerify;

    public AuthOtpFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_auth_otp, container, false);

        btnVerify = view.findViewById(R.id.btnVerify);

        btnVerify.setOnClickListener(v -> {
            // Show loading GIF
            LoadingGifFragment loadingFragment = new LoadingGifFragment();
            loadingFragment.setCancelable(false); // Optional: prevent dismiss by user
            loadingFragment.show(getParentFragmentManager(), "loading");

            // Wait 1 second then navigate
            new Handler().postDelayed(() -> {
                // Dismiss the loading
                loadingFragment.dismiss();

                // Navigate to Create PIN screen
                NavHostFragment.findNavController(AuthOtpFragment.this)
                        .navigate(R.id.action_authOtpFragment_to_authPinSetupFragment);

            }, 1000); // 1000ms = 1 second
        });

        return view;
    }
}
