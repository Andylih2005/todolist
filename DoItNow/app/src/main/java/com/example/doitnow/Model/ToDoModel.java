package com.example.doitnow.Model;

import android.util.Log;

public class ToDoModel {
    private int id,status;
    private String task;
    private String startTime;
    private String endTime;
    private String date;

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getTask() {
        return task;
    }

    public void setTask(String task) {
        this.task = task;
    }
    public String getStartTime() { return startTime; }
    public void setStartTime(String time) { this.startTime = time; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String time) { this.endTime = time; }
    public String ToString()
    {
        return task+" 开始时间："+startTime+" 结束时间："+endTime+"\n";
    }
}
