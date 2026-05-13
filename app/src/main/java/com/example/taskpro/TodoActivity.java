package com.example.taskpro;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class TodoActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TaskAdapter adapter;
    private List<Task> taskList;
    private DatabaseReference dbRef;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_todo);

        // Initialize Firebase Auth and Database
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        dbRef = FirebaseDatabase.getInstance().getReference("tasks").child(userId);

        taskList = new ArrayList<>();
        recyclerView = findViewById(R.id.recyclerView);
        Button profileButton = findViewById(R.id.profileButton);
        Button addButton = findViewById(R.id.addButton);

        // Setup RecyclerView with Adapter
        adapter = new TaskAdapter(this, taskList, dbRef);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Fetch data from Firebase in real-time
        fetchTasksFromFirebase();

        // Show dialog to add new task
        addButton.setOnClickListener(v -> showAddTaskDialog());

        // Navigate to ProfileActivity
        profileButton.setOnClickListener(v -> {
            startActivity(new Intent(TodoActivity.this, ProfileActivity.class));
        });
    }

    private void fetchTasksFromFirebase() {
        // This listener will trigger every time data changes in Firebase
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                taskList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Task task = data.getValue(Task.class);
                    if (task != null) {
                        taskList.add(task);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(TodoActivity.this, "Database Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddTaskDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        }

        EditText taskEditText = dialogView.findViewById(R.id.taskEditText);
        TextView cancelButton = dialogView.findViewById(R.id.cancelButton);
        Button addTaskConfirmButton = dialogView.findViewById(R.id.addTaskConfirmButton);

        cancelButton.setOnClickListener(v -> dialog.dismiss());

        addTaskConfirmButton.setOnClickListener(v -> {
            String taskTitle = taskEditText.getText().toString().trim();
            if (!taskTitle.isEmpty()) {
                // Generate unique key for task
                String taskId = dbRef.push().getKey();
                Task newTask = new Task(taskId, taskTitle, false);

                // Save to Firebase
                if (taskId != null) {
                    dbRef.child(taskId).setValue(newTask);
                }
                dialog.dismiss();
            }
        });

        dialog.show();
    }
}