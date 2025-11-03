package com.example.clothingshop.ui.auth.login;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.clothingshop.R;
import com.example.clothingshop.ui.auth.register.RegisterFragment;

public class LoginActivity extends AppCompatActivity {

    public static Intent createIntent(Context context) {
        return new Intent(context, LoginActivity.class);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.login_fragment_container, new LoginFragment())
                    .commit();
        }
    }
    
    public void navigateToRegister() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.login_fragment_container, new RegisterFragment())
                .addToBackStack(null)
                .commit();
    }
} 