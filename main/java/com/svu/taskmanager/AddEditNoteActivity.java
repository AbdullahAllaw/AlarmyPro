package com.svu.taskmanager;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.svu.taskmanager.db.DBHelper;

/** @noinspection ALL*/
public class AddEditNoteActivity extends BaseActivity {
    private long noteId = -1;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_note);

        EditText etText = findViewById(R.id.etNoteText);
        if (noteId != -1) {
            DBHelper db = new DBHelper(this);
            android.database.Cursor c = db.getNoteById(noteId);
            if (c.moveToFirst()) {
                etText.setText(c.getString(c.getColumnIndexOrThrow("note_text")));
                android.widget.EditText etTag = findViewById(R.id.etTag);
                if (etTag != null) etTag.setText(c.getString(c.getColumnIndexOrThrow("tag")));
            }
            c.close();
        }

        EditText etTag = findViewById(R.id.etTag);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnDelete = findViewById(R.id.btnDelete);

        btnSave.setOnClickListener(v -> {
            DBHelper db = new DBHelper(this);
            String text = etText.getText().toString().trim();
            String tag = etTag.getText().toString().trim();
            if (text.isEmpty()) { Toast.makeText(this, "النص مطلوب", Toast.LENGTH_SHORT).show(); return; }
            if (noteId == -1) db.insertNote(text, tag);
            else db.updateNote(noteId, text, tag);
            soundManager.playClick();
            finish();
        });

        btnDelete.setOnClickListener(v -> {
            if (noteId != -1) {
                DBHelper db = new DBHelper(this);
                db.deleteNote(noteId);
                Toast.makeText(this, "تم الحذف", Toast.LENGTH_SHORT).show();
                soundManager.playClick();
                finish();
            } else {
                Toast.makeText(this, "لا يوجد عنصر محدد", Toast.LENGTH_SHORT).show();
            }
        });
    }
}