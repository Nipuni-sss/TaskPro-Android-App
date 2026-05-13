package com.example.taskpro;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;

public class DevInfoActivity extends AppCompatActivity {

    Button exitButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dev_info);

        exitButton = findViewById(R.id.exitButton);

        exitButton.setOnClickListener(v -> {
            finish();
        });
    }
}