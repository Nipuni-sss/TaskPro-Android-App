package com.example.taskpro;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

// Firebase imports
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfileActivity extends AppCompatActivity {

    // UI elements
    private Button btnEditInfo, btnSignOut, btnDevInfo;
    private TextView tvUsernameDisplay, tvEmailDisplay;

    // Firebase references
    private DatabaseReference userRef;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Get current User ID from Firebase Authentication
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Reference to the specific user in the Realtime Database
        userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);

        // Link Java variables to XML layout IDs (Using IDs from image_640cb9.png)
        tvUsernameDisplay = findViewById(R.id.usernameText);
        tvEmailDisplay = findViewById(R.id.emailText);

        btnEditInfo = findViewById(R.id.btnEditInfo);
        btnSignOut = findViewById(R.id.btnSignOut);
        btnDevInfo = findViewById(R.id.btnDevInfo);

        // Start listening for data changes in Firebase for Realtime Updates
        fetchAndDisplayUserData();

        // Handle Edit Profile button click
        btnEditInfo.setOnClickListener(v -> showEditInfoDialog());

        // Handle Sign-out button click
        btnSignOut.setOnClickListener(v -> showSignOutDialog());

        // Handle Developer Info button click
        btnDevInfo.setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, DevInfoActivity.class));
        });
    }

    // Method to read data from Firebase and update UI in Realtime
    private void fetchAndDisplayUserData() {
        userRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Pull name and email from the database snapshot
                    String name = snapshot.child("name").getValue(String.class);
                    String email = snapshot.child("email").getValue(String.class);

                    // Update the screen text immediately with the correct format
                    tvUsernameDisplay.setText("Username: " + name);
                    tvEmailDisplay.setText("Email: " + email);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProfileActivity.this, "Database Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Method to show the Edit Info Popup (Dialog)
    private void showEditInfoDialog() {
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.activity_edit_profile, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        }

        EditText editUsername = dialogView.findViewById(R.id.editUsername);
        EditText editEmail = dialogView.findViewById(R.id.editEmail);
        Button btnOk = dialogView.findViewById(R.id.btnOk);
        TextView tvCancel = dialogView.findViewById(R.id.tvCancel);

        // Logic for the OK/Save button inside the dialog
        btnOk.setOnClickListener(v -> {
            String newName = editUsername.getText().toString().trim();
            String newEmail = editEmail.getText().toString().trim();

            if (!newName.isEmpty() && !newEmail.isEmpty()) {
                // Update the values in Firebase Realtime Database
                userRef.child("name").setValue(newName);
                userRef.child("email").setValue(newEmail).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Profile Saved Successfully!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    }
                });
            } else {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            }
        });

        tvCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    // Method to show the Logout Confirmation Popup
    private void showSignOutDialog() {
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.sign_out, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        }

        Button btnConfirmSignOut = dialogView.findViewById(R.id.btnConfirmSignOut);
        TextView btnCancelSignOut = dialogView.findViewById(R.id.btnCancelSignOut);

        btnConfirmSignOut.setOnClickListener(v -> {
            // Sign out from Firebase Auth
            FirebaseAuth.getInstance().signOut();
            dialog.dismiss();

            // Redirect to LoginActivity and clear the task stack
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnCancelSignOut.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}