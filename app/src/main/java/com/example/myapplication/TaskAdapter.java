package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class TaskAdapter extends ArrayAdapter<Task> {
    private Context context;
    private List<Task> tasks;

    public TaskAdapter(@NonNull Context context, @NonNull List<Task> tasks) {
        super(context, 0, tasks);
        this.context = context;
        this.tasks = tasks;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.task_item, parent, false);
        }

        Task task = tasks.get(position);

        TextView numberTextView = convertView.findViewById(R.id.taskNumber);
        TextView titleTextView = convertView.findViewById(R.id.taskTitle);
        TextView deadlineTextView = convertView.findViewById(R.id.taskDeadline);
        CheckBox statusCheckBox = convertView.findViewById(R.id.taskStatus);

        numberTextView.setText((position + 1) + ".");
        titleTextView.setText(task.getTitle());
        deadlineTextView.setText(task.getDeadline());
        statusCheckBox.setChecked(task.isCompleted());

        // Prevent checkbox click from triggering item click
        statusCheckBox.setOnClickListener(v -> {
            task.setCompleted(statusCheckBox.isChecked());
        });

        return convertView;
    }
}
