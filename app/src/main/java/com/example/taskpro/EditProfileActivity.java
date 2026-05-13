package com.example.taskpro;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class EditProfileActivity extends AppCompatActivity {

    EditText editUsername, editEmail;
    Button btnOk;
    TextView tvCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // Link Java objects to XML views using the correct IDs
        editUsername = findViewById(R.id.editUsername);
        editEmail = findViewById(R.id.editEmail);
        btnOk = findViewById(R.id.btnOk);
        tvCancel = findViewById(R.id.tvCancel);

        // Load existing profile details from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("TaskProPrefs", MODE_PRIVATE);
        editUsername.setText(prefs.getString("username", ""));
        editEmail.setText(prefs.getString("email", ""));

        // OK button click: save changes and close
        btnOk.setOnClickListener(v -> {
            String newUsername = editUsername.getText().toString().trim();
            String newEmail = editEmail.getText().toString().trim();

            if (newUsername.isEmpty() || newEmail.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            } else {
                prefs.edit()
                        .putString("username", newUsername)
                        .putString("email", newEmail)
                        .apply();
                Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        // Cancel text: just close the activity
        tvCancel.setOnClickListener(v -> finish());
    }
}