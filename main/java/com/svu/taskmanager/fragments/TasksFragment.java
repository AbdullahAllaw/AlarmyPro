package com.svu.taskmanager.fragments;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.svu.taskmanager.AddEditTaskActivity;
import com.svu.taskmanager.R;
import com.svu.taskmanager.adapter.TaskAdapter;
import com.svu.taskmanager.db.DBHelper;
import com.svu.taskmanager.model.Task;
import java.util.ArrayList;
import java.util.List;

public class TasksFragment extends Fragment {
    @Override public void onResume(){ super.onResume(); if(adapter!=null) adapter.update(loadTasks()); }
    private TaskAdapter adapter;
    private DBHelper db;
    public TasksFragment() {}
    @Override public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tasks, container, false);
    }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = new DBHelper(requireContext());
        RecyclerView rv = view.findViewById(R.id.recyclerTasks);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new TaskAdapter(requireContext(), loadTasks());
        adapter.setOnItemClickListener(t -> {
            Intent i = new Intent(getContext(), AddEditTaskActivity.class);
            i.putExtra("taskId", t.id);
            startActivity(i);
        });
        rv.setAdapter(adapter);
        FloatingActionButton fab = view.findViewById(R.id.fabAddTask);
        fab.setOnClickListener(v -> { new com.svu.taskmanager.util.SoundManager(requireContext()).playClick(); startActivity(new Intent(getContext(), AddEditTaskActivity.class)); });
        EditText search = view.findViewById(R.id.searchTasks);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { adapter.update(loadTasks(s.toString())); }
        });
    }
    private List<Task> loadTasks() { return loadTasks(""); }
    private List<Task> loadTasks(String keyword) {
        List<Task> list = new ArrayList<>();
        Cursor c = db.getTasks(keyword);
        while (c.moveToNext()) {
            Task t = new Task(
                c.getLong(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("title")),
                c.getString(c.getColumnIndexOrThrow("description")),
                c.getInt(c.getColumnIndexOrThrow("priority")),
                c.getString(c.getColumnIndexOrThrow("due_date")),
                c.getInt(c.getColumnIndexOrThrow("is_done"))==1
            );
            list.add(t);
        }
        c.close();
        return list;
    }
}