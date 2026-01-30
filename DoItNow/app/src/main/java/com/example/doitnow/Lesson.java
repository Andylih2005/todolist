package com.example.doitnow;

import android.util.Log;

import com.example.doitnow.Model.ToDoModel;

import java.text.SimpleDateFormat;
import java.util.Date;


import java.util.Date;

public class Lesson {
    public String name;
    public String teacher;
    public String classroom;
    public int fromClass;
    public int endClass;
    public int day;
    public Date date;
    private String[] startTime = {
            "00:00", "08:00", "08:50", "09:50", "10:40", "11:30",
            "14:05", "14:55", "15:45", "16:40", "17:30", "18:30", "19:20", "20:10"
    };
    private String[] endTime={
            "00:00","08:45","09:35","10:35","11:25","12:15","14:50","15:40","16:30","17:25","18:15","19:15","20:05","20:55"};
    public void display()
    {
        Log.d("Curriculum_Display",name+classroom);
    }
    public ToDoModel toTodoModel()
    {
        ToDoModel task=new ToDoModel();
        task.setTask(name);
        SimpleDateFormat sdf=new SimpleDateFormat("yyyy-M-d");
        String starttime=sdf.format(date)+" "+startTime[fromClass];
        String endtime=sdf.format(date)+" "+endTime[endClass];
        task.setStartTime(starttime);
        task.setEndTime(endtime);
        task.setStatus(0);
        return task;
    }
}
