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

public class AuthPinLoginFragment extends Fragment {

    private Button btnLogin;

    public AuthPinLoginFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_auth_login, container, false);

        btnLogin = view.findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            // Show loading GIF
            LoadingGifFragment loadingFragment = new LoadingGifFragment();
            loadingFragment.setCancelable(false);
            loadingFragment.show(getParentFragmentManager(), "loading");

            // Wait 1 second, then start HomeActivity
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
