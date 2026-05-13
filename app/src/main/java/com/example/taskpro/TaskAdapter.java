package com.example.taskpro;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DatabaseReference;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private Context context;
    private List<Task> tasks;
    private DatabaseReference dbRef;

    public TaskAdapter(Context context, List<Task> tasks, DatabaseReference dbRef) {
        this.context = context;
        this.tasks = tasks;
        this.dbRef = dbRef;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);
        holder.taskTitle.setText(task.getTitle());
        holder.taskCheckbox.setChecked(task.isCompleted());

        // Update completion status in Firebase
        holder.taskCheckbox.setOnClickListener(v -> {
            dbRef.child(task.getTaskId()).child("completed").setValue(holder.taskCheckbox.isChecked());
        });

        // Delete task from Firebase
        holder.deleteButton.setOnClickListener(v -> {
            dbRef.child(task.getTaskId()).removeValue();
        });

        // Edit task - Show Edit Dialog
        holder.editButton.setOnClickListener(v -> {
            showEditTaskDialog(task);
        });
    }

    private void showEditTaskDialog(Task task) {
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_task, null);
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        }

        TextView dialogTitle = dialogView.findViewById(R.id.dialogTitle);
        EditText taskEditText = dialogView.findViewById(R.id.taskEditText);
        TextView cancelButton = dialogView.findViewById(R.id.cancelButton);
        Button updateButton = dialogView.findViewById(R.id.addTaskConfirmButton);

        // Set current task data to dialog
        dialogTitle.setText("Edit Task");
        taskEditText.setText(task.getTitle());
        updateButton.setText("Update");

        cancelButton.setOnClickListener(v -> dialog.dismiss());

        updateButton.setOnClickListener(v -> {
            String updatedTitle = taskEditText.getText().toString().trim();
            if (!updatedTitle.isEmpty()) {
                // Update specific task in Firebase
                dbRef.child(task.getTaskId()).child("title").setValue(updatedTitle)
                        .addOnCompleteListener(t -> {
                            if (t.isSuccessful()) {
                                Toast.makeText(context, "Task Updated!", Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                            }
                        });
            }
        });

        dialog.show();
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView taskTitle;
        CheckBox taskCheckbox;
        ImageButton editButton, deleteButton;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            taskTitle = itemView.findViewById(R.id.taskTitle);
            taskCheckbox = itemView.findViewById(R.id.taskCheckbox);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}