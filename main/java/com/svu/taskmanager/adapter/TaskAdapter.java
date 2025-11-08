package com.svu.taskmanager.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import androidx.appcompat.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.svu.taskmanager.R;
import com.svu.taskmanager.db.DBHelper;
import com.svu.taskmanager.AddEditTaskActivity;
import com.svu.taskmanager.model.Task;
import java.util.ArrayList;
import java.util.List;

/** @noinspection ALL*/
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.VH> {
    public interface OnTaskClickListener { void onTaskClick(Task t); }
    private final Context context; private final DBHelper db; private OnTaskClickListener listener;
    private final List<Task> data;
    public TaskAdapter(Context ctx, List<Task> initial) {
    this.context = ctx; this.db = new DBHelper(ctx);
    this.data = new ArrayList<>();
    if (initial != null) this.data.addAll(initial);
}
    @SuppressLint("NotifyDataSetChanged")
    public void update(List<Task> newData) { data.clear(); data.addAll(newData); notifyDataSetChanged(); }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false); return new VH(v);
    }
    @SuppressLint("SetTextI18n")
    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Task t = data.get(position);
        h.tvTitle.setText(t.title);
        h.tvDesc.setText(t.description);
        h.tvDue.setText("تاريخ: " + (t.dueDate==null ? "-" : t.dueDate));
        h.tvPriority.setText("أولوية: " + t.priority);
        h.cbDone.setOnCheckedChangeListener(null);
        h.cbDone.setChecked(t.isDone);
        h.cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            t.isDone = isChecked;
            db.updateTask(t.id, t.title, t.description, t.priority, t.dueDate, isChecked?1:0);
        });
        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onTaskClick(t);
            else {
                Intent i = new Intent(context, AddEditTaskActivity.class);
                i.putExtra("taskId", t.id);
                context.startActivity(i);
            }
        });
        h.btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(context, AddEditTaskActivity.class);
            i.putExtra("taskId", t.id);
            context.startActivity(i);
        });
        h.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                .setMessage("هل تريد حذف المهمة نهائيا؟")
                .setPositiveButton("نعم", (d,which)->{
                    db.deleteTask(t.id);
                    data.remove(position);
                    notifyItemRemoved(position);
                })
                .setNegativeButton("لا", null)
                .show();
        });
    }

    @Override public int getItemCount() { return data.size(); }
    public void setOnItemClickListener(OnTaskClickListener l){ this.listener = l; }
static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvDue, tvPriority; CheckBox cbDone; View btnEdit, btnDelete;
        VH(@NonNull View v) { super(v);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvDesc = v.findViewById(R.id.tvDescription);
            tvDue = v.findViewById(R.id.tvDueDate);
            tvPriority = v.findViewById(R.id.tvPriority);
            cbDone = v.findViewById(R.id.cbDone);
            btnEdit = v.findViewById(R.id.btnEditTask);
            btnDelete = v.findViewById(R.id.btnDeleteTask);
        }
    }
}