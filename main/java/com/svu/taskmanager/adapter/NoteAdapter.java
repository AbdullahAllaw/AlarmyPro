package com.svu.taskmanager.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import androidx.appcompat.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.svu.taskmanager.R;
import com.svu.taskmanager.db.DBHelper;
import com.svu.taskmanager.AddEditNoteActivity;
import com.svu.taskmanager.model.Note;
import java.util.ArrayList;
import java.util.List;

/** @noinspection ALL*/
public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.VH> {
    private final Context context; private final DBHelper db;
    private final List<Note> data;
    public NoteAdapter(Context ctx, List<Note> initial) {
        this.db = new DBHelper(ctx);
    this.context = ctx;
    this.data = new ArrayList<>();
    if (initial != null) this.data.addAll(initial);
}
    @SuppressLint("NotifyDataSetChanged")
    public void update(List<Note> newData) { data.clear(); data.addAll(newData); notifyDataSetChanged(); }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false); return new VH(v);
    }
    @SuppressLint("SetTextI18n")
    @Override public void onBindViewHolder(@NonNull VH v, int position) {
        Note n = data.get(position);
        v.tvText.setText(n.text);
        v.tvTag.setText("وسم: " + (n.tag==null? "-" : n.tag));
        v.tvCreated.setText("أُنشئت: " + n.createdAt);
        v.itemView.setOnClickListener(view -> {
            Intent i = new Intent(context, AddEditNoteActivity.class);
            i.putExtra("noteId", n.id);
            context.startActivity(i);
        });
        v.btnEdit.setOnClickListener(view -> {
            Intent i = new Intent(context, AddEditNoteActivity.class);
            i.putExtra("noteId", n.id);
            context.startActivity(i);
        });
        v.btnDelete.setOnClickListener(view -> {
            new AlertDialog.Builder(context)
                .setMessage("هل تريد حذف الملاحظة نهائيا؟")
                .setPositiveButton("نعم", (d,which)->{
                    db.deleteNote(n.id);
                    data.remove(position);
                    notifyItemRemoved(position);
                })
                .setNegativeButton("لا", null)
                .show();
        });
    }

    @Override public int getItemCount() { return data.size(); }
    static class VH extends RecyclerView.ViewHolder {
        TextView tvText, tvTag, tvCreated; View btnEdit, btnDelete;
        VH(@NonNull View v) { super(v);
            tvText = v.findViewById(R.id.tvNoteText);
            tvTag = v.findViewById(R.id.tvTag);
            tvCreated = v.findViewById(R.id.tvCreatedAt);
            btnEdit = v.findViewById(R.id.btnEditNote);
            btnDelete = v.findViewById(R.id.btnDeleteNote);
        }
    }
}