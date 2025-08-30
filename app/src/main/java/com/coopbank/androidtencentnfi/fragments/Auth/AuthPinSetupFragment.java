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

public class AuthPinSetupFragment extends Fragment {

    private Button btnNext;

    public AuthPinSetupFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_auth_create_pin, container, false);

        btnNext = view.findViewById(R.id.btnSetPin);

        btnNext.setOnClickListener(v -> {
            // Show loading GIF
            LoadingGifFragment loadingFragment = new LoadingGifFragment();
            loadingFragment.setCancelable(false);
            loadingFragment.show(getParentFragmentManager(), "loading");

            // Wait 1 second, then navigate to Confirm PIN
            new Handler().postDelayed(() -> {
                loadingFragment.dismiss();
                NavHostFragment.findNavController(AuthPinSetupFragment.this)
                        .navigate(R.id.action_authPinSetupFragment_to_authPinConfirmFragment);
            }, 1000); // 1-second delay
        });

        return view;
    }
}
