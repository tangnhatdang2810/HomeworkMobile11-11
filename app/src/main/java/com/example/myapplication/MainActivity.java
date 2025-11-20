package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ListView taskListView;
    private FloatingActionButton fabAddTask;
    private ArrayList<Task> taskList;
    private TaskAdapter taskAdapter;
    
    private ActivityResultLauncher<Intent> addEditTaskLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        taskListView = findViewById(R.id.taskListView);
        fabAddTask = findViewById(R.id.fabAddTask);

        // Initialize task list with sample data
        taskList = new ArrayList<>();
        taskList.add(new Task("Học bài Android", "Hoàn thành bài tập về ListView và Navigation", "15/11/2025", false));
        taskList.add(new Task("Đi siêu thị", "Mua sữa, bánh mì, trứng và rau củ", "12/11/2025", true));
        taskList.add(new Task("Họp nhóm", "Thảo luận đồ án môn Lập trình di động lúc 14h", "13/11/2025", false));
        
        // Sort tasks by deadline
        sortTasksByDeadline();
        
        taskAdapter = new TaskAdapter(this, taskList);
        taskListView.setAdapter(taskAdapter);

        // Setup Activity Result Launcher for navigation with result
        addEditTaskLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Task task = (Task) result.getData().getSerializableExtra("task");
                        int position = result.getData().getIntExtra("position", -1);

                        if (position == -1) {
                            // Add new task
                            taskList.add(task);
                        } else {
                            // Update existing task
                            taskList.set(position, task);
                        }
                        // Sort and update
                        sortTasksByDeadline();
                        taskAdapter.notifyDataSetChanged();
                    }
                }
        );

        // FAB click listener - Add new task
        fabAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
            addEditTaskLauncher.launch(intent);
        });

        // ListView item click listener - Edit existing task
        taskListView.setOnItemClickListener((parent, view, position, id) -> {
            Task selectedTask = taskList.get(position);
            Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
            intent.putExtra("task", selectedTask);
            intent.putExtra("position", position);
            addEditTaskLauncher.launch(intent);
        });
    }

    private void sortTasksByDeadline() {
        Collections.sort(taskList, new Comparator<Task>() {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

            @Override
            public int compare(Task t1, Task t2) {
                try {
                    Date date1 = dateFormat.parse(t1.getDeadline());
                    Date date2 = dateFormat.parse(t2.getDeadline());
                    if (date1 != null && date2 != null) {
                        return date1.compareTo(date2);
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                return 0;
            }
        });
    }
}