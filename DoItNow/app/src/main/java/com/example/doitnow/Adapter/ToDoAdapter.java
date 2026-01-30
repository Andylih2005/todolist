package com.example.doitnow.Adapter;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doitnow.AddNewTask;
import com.example.doitnow.Model.ToDoModel;
import com.example.doitnow.R;
import com.example.doitnow.Utils.DatabaseHandler;

import java.util.List;

public class ToDoAdapter extends RecyclerView.Adapter<ToDoAdapter.ViewHolder> {
    private List<ToDoModel> todolist;
    private FragmentActivity activity;
    private DatabaseHandler db;

    public ToDoAdapter(DatabaseHandler db, FragmentActivity activity, List<ToDoModel> todolist) {
        this.db = db;
        this.activity = activity;
        this.todolist = todolist;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.task_layout, parent, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        db.openDatabase();
        ToDoModel item = todolist.get(position);
        holder.task.setText(item.getTask());
        holder.task.setChecked(toBoolean(item.getStatus()));
        holder.task.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                db.updateStatus(item.getId(), isChecked ? 1 : 0);
            }
        });
        holder.time.setText("開始: " + item.getStartTime() + "\n結束: " + item.getEndTime());
    }

    @Override
    public int getItemCount() {
        return todolist != null ? todolist.size() : 0;
    }

    private boolean toBoolean(int n) {
        return n != 0;
    }

    public void setTasks(List<ToDoModel> todolist) {
        this.todolist = todolist;
        notifyDataSetChanged();
    }

    public void editItem(int position) {
        ToDoModel item = todolist.get(position);
        Bundle bundle = new Bundle();
        bundle.putInt("id", item.getId());
        bundle.putString("task", item.getTask());
        bundle.putString("startTime", item.getStartTime());
        bundle.putString("endTime", item.getEndTime());


        AddNewTask fragment = new AddNewTask();
        fragment.setArguments(bundle);

        if (activity instanceof FragmentActivity) {
            fragment.show(((FragmentActivity) activity).getSupportFragmentManager(), AddNewTask.TAG);
        } else {
            Log.e("ToDoAdapter", "Activity is null or not a FragmentActivity");
        }

    }

    public int deleteItem(int position) {
        ToDoModel item = todolist.get(position);
        db.deleteTask(item.getId());
        todolist.remove(position);
        notifyItemRemoved(position);
        return item.getId();
    }

    public Context getContext() {
        return activity;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox task;
        TextView  time;
        public ViewHolder(@NonNull View view) {
            super(view);
            task = view.findViewById(R.id.todoCheckBox);
            time = view.findViewById(R.id.task_time);
        }
    }
}
