package com.svu.taskmanager;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import com.svu.taskmanager.db.DBHelper;
import com.svu.taskmanager.util.AlarmScheduler;
import java.util.Calendar;

/** @noinspection ALL*/
public class AddEditTaskActivity extends BaseActivity {
    private long taskId = -1;
    @SuppressLint("SetTextI18n")
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        EditText etTitle = findViewById(R.id.etTitle);
        EditText etDesc = findViewById(R.id.etDesc);
        EditText etDue = findViewById(R.id.etDueDate);
        Spinner spPriority = findViewById(R.id.spPriority);
        CheckBox cbDone = findViewById(R.id.cbDone);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnDelete = findViewById(R.id.btnDelete);

        String[] priorities = {"عادي", "مهم", "عاجل"};
        spPriority.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, priorities));

        etDue.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                @SuppressLint("DefaultLocale") String m = String.format("%02d", month+1);
                @SuppressLint("DefaultLocale") String d = String.format("%02d", dayOfMonth);
                etDue.setText(year + "-" + m + "-" + d + " 09:00");
            }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show();
        });

        Intent i = getIntent();
        if (i != null && i.hasExtra("taskId")) {
            taskId = i.getLongExtra("taskId", -1);
        }

        if (taskId != -1) {
            DBHelper db = new DBHelper(this);
            android.database.Cursor c = db.getTaskById(taskId);
            if (c.moveToFirst()) {
                etTitle.setText(c.getString(c.getColumnIndexOrThrow("title")));
                etDesc.setText(c.getString(c.getColumnIndexOrThrow("description")));
                etDue.setText(c.getString(c.getColumnIndexOrThrow("due_date")));
                int pr = c.getInt(c.getColumnIndexOrThrow("priority"));
                spPriority.setSelection(Math.max(0, Math.min(2, pr-1)));
                cbDone.setChecked(c.getInt(c.getColumnIndexOrThrow("is_done"))==1);
            }
            c.close();
        }

        btnSave.setOnClickListener(v -> {
            DBHelper db = new DBHelper(this);
            String title = etTitle.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();
            String due = etDue.getText().toString().trim();
            int priority = spPriority.getSelectedItemPosition() + 1;
            int isDone = cbDone.isChecked() ? 1 : 0;
            if (title.isEmpty()) { Toast.makeText(this, "العنوان مطلوب حصرا", Toast.LENGTH_SHORT).show(); return; }

            if (taskId == -1) {
                long id = db.insertTask(title, desc, priority, due, isDone);
                if (due != null && !due.isEmpty()) {
                    db.insertReminder(id, due);
                    AlarmScheduler.schedule(this, id, due, title);
                }
                Toast.makeText(this, "تمت اضافة مهمة", Toast.LENGTH_SHORT).show();
            } else {
                db.updateTask(taskId, title, desc, priority, due, isDone);
                Toast.makeText(this, "تم التحديث بنجاح", Toast.LENGTH_SHORT).show();
            }
            soundManager.playClick();
            finish();
        });

        btnDelete.setOnClickListener(v -> {
            if (taskId != -1) {
                DBHelper db = new DBHelper(this);
                db.deleteTask(taskId);
                Toast.makeText(this, "تم حذف المهمة", Toast.LENGTH_SHORT).show();
                soundManager.playClick();
                finish();
            } else {
                Toast.makeText(this, "لا يوجد عنصر محدد", Toast.LENGTH_SHORT).show();
            }
        });
    }
}