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
import com.svu.taskmanager.AddEditNoteActivity;
import com.svu.taskmanager.R;
import com.svu.taskmanager.adapter.NoteAdapter;
import com.svu.taskmanager.db.DBHelper;
import com.svu.taskmanager.model.Note;
import java.util.ArrayList;
import java.util.List;

public class NotesFragment extends Fragment {
    @Override public void onResume(){ super.onResume(); if(adapter!=null) adapter.update(loadNotes()); }
    private NoteAdapter adapter;
    private DBHelper db;
    public NotesFragment() {}
    @Override public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_notes, container, false);
    }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = new DBHelper(requireContext());
        RecyclerView rv = view.findViewById(R.id.recyclerNotes);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NoteAdapter(requireContext(), loadNotes());
        rv.setAdapter(adapter);
        FloatingActionButton fab = view.findViewById(R.id.fabAddNote);
        fab.setOnClickListener(v -> { new com.svu.taskmanager.util.SoundManager(requireContext()).playClick(); startActivity(new Intent(getContext(), AddEditNoteActivity.class)); });
        EditText search = view.findViewById(R.id.searchNotes);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { adapter.update(loadNotes(s.toString())); }
        });
    }
    private List<Note> loadNotes() { return loadNotes(""); }
    private List<Note> loadNotes(String keyword) {
        List<Note> list = new ArrayList<>();
        Cursor c = db.getNotes(keyword);
        while (c.moveToNext()) {
            Note n = new Note(
                c.getLong(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("note_text")),
                c.getString(c.getColumnIndexOrThrow("tag")),
                c.getString(c.getColumnIndexOrThrow("created_at"))
            );
            list.add(n);
        }
        c.close();
        return list;
    }
}