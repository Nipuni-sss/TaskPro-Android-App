package com.example.taskpro;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Firebase Auth initialize
        mAuth = FirebaseAuth.getInstance();

        // wait 2 s
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // check current user
            FirebaseUser currentUser = mAuth.getCurrentUser();

            if (currentUser != null) {
                // pass  to TodoActivity
                startActivity(new Intent(MainActivity.this, TodoActivity.class));
            } else {
                // pass LoginActivity
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            }
            finish(); // Splash screen
        }, 2000);
    }
}