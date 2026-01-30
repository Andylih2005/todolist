package com.example.doitnow.Utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.doitnow.Model.ToDoModel;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHandler extends SQLiteOpenHelper {

    private static final int VERSION = 4; // 升級版本號以觸發 onUpgrade
    private static final String NAME = "toDoListDatabase.db";
    private static final String TODO_TABLE = "todo";
    private static final String ID = "id";
    private static final String TASK = "task";
    private static final String STATUS = "status";
    private static final String START_TIME = "start_time";
    private static final String END_TIME = "end_time";

    private static final String CREATE_TODO_TABLE =
            "CREATE TABLE " + TODO_TABLE + " (" +
                    ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    TASK + " TEXT, " +
                    STATUS + " INTEGER, " +
                    START_TIME + " TEXT, " +
                    END_TIME + " TEXT)";

    private SQLiteDatabase db;

    public DatabaseHandler(Context context) {
        super(context, NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TODO_TABLE + "(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "task TEXT, " +
                "status INTEGER, " +
                "start_time TEXT, " +
                "end_time TEXT)");
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TODO_TABLE);
        onCreate(db);
    }

    public void openDatabase() {
        db = this.getWritableDatabase();
    }

    public int insertTask(ToDoModel task) {
        ContentValues cv = new ContentValues();
        cv.put(TASK, task.getTask());
        cv.put(STATUS, 0);
        cv.put(START_TIME, task.getStartTime());
        cv.put(END_TIME, task.getEndTime());
        int newID= (int) db.insert(TODO_TABLE, null, cv);
        return newID;
    }

    public List<ToDoModel> getAllTasks() {
        List<ToDoModel> taskList = new ArrayList<>();
        Cursor cur = null;
        db.beginTransaction();
        try {
            cur = db.query(TODO_TABLE, null, null, null, null, null, null);
            if (cur != null && cur.moveToFirst()) {
                do {
                    ToDoModel task = new ToDoModel();
                    task.setId(cur.getInt(cur.getColumnIndexOrThrow(ID)));
                    task.setTask(cur.getString(cur.getColumnIndexOrThrow(TASK)));
                    task.setStatus(cur.getInt(cur.getColumnIndexOrThrow(STATUS)));
                    task.setStartTime(cur.getString(cur.getColumnIndexOrThrow(START_TIME)));
                    task.setEndTime(cur.getString(cur.getColumnIndexOrThrow(END_TIME)));
                    taskList.add(task);
                } while (cur.moveToNext());
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            if (cur != null) cur.close();
        }
        return taskList;
    }

    public void updateStatus(int id, int status) {
        ContentValues cv = new ContentValues();
        cv.put(STATUS, status);
        db.update(TODO_TABLE, cv, ID + "=?", new String[]{String.valueOf(id)});
    }

    public void updateTask(ToDoModel task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(TASK, task.getTask());
        values.put(START_TIME, task.getStartTime());
        values.put(END_TIME, task.getEndTime());
        values.put(STATUS, task.getStatus());
        db.update(TODO_TABLE, values, ID + "=?", new String[]{String.valueOf(task.getId())});
    }


    public void deleteTask(int id) {
        db.delete(TODO_TABLE, ID + "=?", new String[]{String.valueOf(id)});
    }

    public List<ToDoModel> getTasksByDate(String date) {
        List<ToDoModel> taskList = new ArrayList<>();
        Cursor cur = db.query(TODO_TABLE, null, START_TIME + " LIKE ?", new String[]{date + "%"}, null, null, null);
        if (cur != null && cur.moveToFirst()) {
            do {
                ToDoModel task = new ToDoModel();
                task.setId(cur.getInt(cur.getColumnIndexOrThrow(ID)));
                task.setTask(cur.getString(cur.getColumnIndexOrThrow(TASK)));
                task.setStatus(cur.getInt(cur.getColumnIndexOrThrow(STATUS)));
                task.setStartTime(cur.getString(cur.getColumnIndexOrThrow(START_TIME)));
                task.setEndTime(cur.getString(cur.getColumnIndexOrThrow(END_TIME)));
                taskList.add(task);
            } while (cur.moveToNext());
            cur.close();
        }
        return taskList;
    }
}
