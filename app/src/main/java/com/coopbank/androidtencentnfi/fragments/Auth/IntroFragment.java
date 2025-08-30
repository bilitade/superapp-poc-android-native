package com.coopbank.androidtencentnfi.fragments.Auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.coopbank.androidtencentnfi.R;

public class IntroFragment extends Fragment {

    private Button btnLogin;
    private Button btnSignup;

    public IntroFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_auth_intro, container, false);

        btnLogin = view.findViewById(R.id.btnLogin);
        btnSignup = view.findViewById(R.id.btnSignup);

        btnLogin.setOnClickListener(v -> {
         // Navigate to PIN login fragment
         NavHostFragment.findNavController(IntroFragment.this)
                   .navigate(R.id.action_introFragment_to_authPinLoginFragment);
        });

        btnSignup.setOnClickListener(v -> {
            // Navigate to Phone number fragment
            NavHostFragment.findNavController(IntroFragment.this)
                    .navigate(R.id.action_introFragment_to_authPhoneFragment);
        });

        return view;
    }
}
