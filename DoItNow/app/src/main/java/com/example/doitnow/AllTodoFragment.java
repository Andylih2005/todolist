package com.example.doitnow;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doitnow.Adapter.ToDoAdapter;
import com.example.doitnow.Model.ToDoModel;
import com.example.doitnow.Utils.DatabaseHandler;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AllTodoFragment extends Fragment {

    private RecyclerView recyclerView;
    private ToDoAdapter adapter;
    private List<ToDoModel> taskList;
    private static boolean hasShownDialog = false;
    private static boolean finish=false;
    private DatabaseHandler db;
    @Override
    public void onStart() {
        super.onStart();
        if(!hasShownDialog) {
            hasShownDialog = true;
            checkExpiredTasks();
        }
        refreshTaskList();
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_alltodo, container, false);

        db = new DatabaseHandler(requireContext());
        db.openDatabase();

        recyclerView = view.findViewById(R.id.tasksRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        taskList = db.getAllTasks();
        Collections.reverse(taskList);

        adapter = new ToDoAdapter(db, requireActivity(), taskList);
        recyclerView.setAdapter(adapter);
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new RecyclerItemTouchHelper(adapter));
        itemTouchHelper.attachToRecyclerView(recyclerView);

        getParentFragmentManager().setFragmentResultListener("taskAdded", this, (key, bundle) -> {
            boolean added = bundle.getBoolean("taskAdded", false);
            if (added) {
                refreshTaskList();
            }
        });
        return view;
    }
    private void checkExpiredTasks() {
        List<ToDoModel> allTasks = db.getAllTasks();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        Date now = new Date();

        // 收集過期任務
        List<ToDoModel> expiredTasks = new ArrayList<>();
        for (ToDoModel task : allTasks) {
            try {
                Date endTime = sdf.parse(task.getEndTime());
                if (endTime != null && endTime.before(now)) {
                    expiredTasks.add(task);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // 開始顯示對話框（依序處理）
        showDialogsSequentially(expiredTasks, 0);
    }
    private void showDialogsSequentially(List<ToDoModel> tasks, int index) {
        if (index >= tasks.size()) return; // 全部顯示完了

        ToDoModel task = tasks.get(index);
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle("任務已過期")
                .setMessage("任務 \"" + task.getTask() + "\" 已過期。\n你是否已完成這個任務？")
                .setCancelable(false) // 禁止按返回鍵關閉
                .setPositiveButton("完成了", (dialog, which) -> {
                    db.deleteTask(task.getId()); // 刪除
                    PlantManager.addPoint();
                    adapter.setTasks(db.getAllTasks()); // 更新 RecyclerView
                    showDialogsSequentially(tasks, index + 1); // 顯示下一個
                })
                .setNegativeButton("還沒", (dialog, which) -> {
                    showDialogsSequentially(tasks, index + 1); // 顯示下一個
                    PlantManager.subtractPoint();
                })
                .show();
    }


    public void refreshData() {
        taskList = db.getAllTasks();
        Collections.reverse(taskList);
        adapter.setTasks(taskList);
        adapter.notifyDataSetChanged();
    }
    public void refreshTaskList() {
        taskList.clear(); // 清空舊資料
        taskList.addAll(db.getAllTasks()); // 重新從資料庫讀取
        Collections.reverse(taskList); // 保持倒序排列（若有這需求）
        adapter.notifyDataSetChanged(); // 通知 RecyclerView 更新
    }

}
