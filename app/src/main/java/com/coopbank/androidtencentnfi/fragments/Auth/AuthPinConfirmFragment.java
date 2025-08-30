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

public class AuthPinConfirmFragment extends Fragment {

    private Button btnConfirm; // Button to proceed to Success screen

    public AuthPinConfirmFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_auth_confirm_pin, container, false);

        btnConfirm = view.findViewById(R.id.btnConfirmPin);

        btnConfirm.setOnClickListener(v -> {
            // Show loading GIF
            LoadingGifFragment loadingFragment = new LoadingGifFragment();
            loadingFragment.setCancelable(false);
            loadingFragment.show(getParentFragmentManager(), "loading");

            // Wait 1 second, then navigate
            new Handler().postDelayed(() -> {
                loadingFragment.dismiss();

                // Navigate to Success screen
                NavHostFragment.findNavController(AuthPinConfirmFragment.this)
                        .navigate(R.id.action_authPinConfirmFragment_to_authSuccessFragment);

            }, 1000); // 1-second delay
        });

        return view;
    }
}
