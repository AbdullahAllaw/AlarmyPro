package com.svu.taskmanager;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;

import com.svu.taskmanager.db.DBHelper;

import java.util.Calendar;
import java.util.Locale;

public class ReportsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        EditText etFrom = findViewById(R.id.etFromDate);
        EditText etTo = findViewById(R.id.etToDate);
        Button btnRunUrgent = findViewById(R.id.btnRunUrgent);
        TextView tvUrgent = findViewById(R.id.tvUrgentResult);
        Button btnRunCompleted = findViewById(R.id.btnRunCompleted);
        TextView tvCompleted = findViewById(R.id.tvCompletedResult);


        makeEditTextDatePicker(etFrom);
        makeEditTextDatePicker(etTo);

        btnRunUrgent.setOnClickListener(v -> {
            String fromIn = safeTrim(etFrom);
            String toIn   = safeTrim(etTo);

            if (fromIn.length() > 10) fromIn = fromIn.substring(0, 10);
            if (toIn.length()   > 10) toIn   = toIn.substring(0, 10);

            String re = "\\d{4}-\\d{2}-\\d{2}";
            boolean fromOk = fromIn.matches(re);
            boolean toOk   = toIn.matches(re);

            String from = fromOk ? fromIn : "1970-01-01";
            String to   = toOk   ? toIn   : "9999-12-31";

            DBHelper db = new DBHelper(this);
            Cursor c = null;
            StringBuilder sb = new StringBuilder();

            try {
                c = db.getUrgentNotesBetween(from, to);
                int count = (c != null) ? c.getCount() : -1;

                if (c != null) {
                    while (c.moveToNext()) {
                        sb.append("• ")
                                .append(c.getString(0))
                                .append("  (")
                                .append(c.getString(1))
                                .append(")\n");
                    }
                }

                if (sb.length() == 0) {
                    String reason;
                    if (!fromOk || !toOk) {
                        reason = "صيغة التاريخ غير صحيحة. استخدم YYYY-MM-DD (مثال 2025-10-23).";
                    } else if (count == 0) {
                        reason = "لا توجد نتائج ضمن هذا المدى.";
                    } else if (count < 0) {
                        reason = "تعذّر جلب البيانات.";
                    } else {
                        reason = "لا توجد نتائج لعرضها.";
                    }
                    tvUrgent.setText(reason);
                } else {
                    tvUrgent.setText(sb.toString());
                }

                if (soundManager != null) soundManager.playClick();
            } catch (Exception e) {
                tvUrgent.setText("حصل خطأ أثناء تنفيذ التقرير.");
            } finally {
                if (c != null) c.close();
                db.close();
            }
        });

        // ===== تقرير المهام المُنجزة =====
        btnRunCompleted.setOnClickListener(v -> {
            DBHelper db = new DBHelper(this);
            Cursor c = null;
            StringBuilder sb = new StringBuilder();

            try {
                c = db.getCompletedTasks();
                int count = (c != null) ? c.getCount() : -1;

                if (c != null) {
                    while (c.moveToNext()) {
                        sb.append("✓ ")
                                .append(c.getString(0))
                                .append("  (")
                                .append(c.getString(1))
                                .append(")\n");
                    }
                }

                tvCompleted.setText(
                        sb.length() == 0
                                ? (count == 0 ? "لا توجد مهام منجزة بعد"
                                : (count < 0 ? "تعذّر جلب البيانات" : "لا توجد مهام منجزة بعد"))
                                : sb.toString()
                );

                if (soundManager != null) soundManager.playClick();
            } catch (Exception e) {
                tvCompleted.setText("حصل خطأ أثناء تنفيذ التقرير.");
            } finally {
                if (c != null) c.close();
                db.close();
            }
        });
    }

    private void makeEditTextDatePicker(EditText et) {
        et.setFocusable(false);
        et.setClickable(true);

        et.setOnClickListener(v -> showDatePickerFor(et));
        et.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) showDatePickerFor(et);
        });
    }

    private void showDatePickerFor(EditText target) {
        Calendar cal = Calendar.getInstance();


        String text = safeTrim(target);
        if (text.matches("\\d{4}-\\d{2}-\\d{2}")) {
            try {
                int y = Integer.parseInt(text.substring(0, 4));
                int m = Integer.parseInt(text.substring(5, 7)) - 1;
                int d = Integer.parseInt(text.substring(8, 10));
                cal.set(y, m, d);
            } catch (Exception ignore) {}
        }

        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dp = new DatePickerDialog(
                this,
                (DatePicker view, int y, int m, int d) -> {
                    String picked = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
                    target.setText(picked);
                },
                year, month, day
        );

        dp.show();
    }

    private static String safeTrim(EditText et) {
        CharSequence cs = et.getText();
        return cs == null ? "" : cs.toString().trim();
    }
}
