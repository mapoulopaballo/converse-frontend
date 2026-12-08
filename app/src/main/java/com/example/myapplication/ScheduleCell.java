package com.example.myapplication;

public class ScheduleCell {
    private Long taskId;
    private String text;
    private int backgroundColor;
    private int textColor;
    private String time;
    private  java.util.List<ScheduleCell> sameHourTasks = new java.util.ArrayList<>();

    public ScheduleCell(String text , int backgroundColor , int textColor) {
        this.text = text;
        this.backgroundColor = backgroundColor;
        this.textColor = textColor;
        this.time = null;
    }

    public ScheduleCell(String text , int backgroundColor ) {
        this(text , backgroundColor , android.graphics.Color.parseColor("#FDFDFD"));
    }

    public ScheduleCell(String text , int backgroundColor , int textColor , String time) {
        this.text = text;
        this.backgroundColor = backgroundColor;
        this.textColor = textColor;
        this.time = time;
    }

    public String getText() {
        return text;
    }
    public int getBackgroundColor() {
        return backgroundColor;
    }
    public int getTextColor() {
        return textColor;
    }
    public  String getTime() {
        return  time;
    }
    public Long getTaskId() {
        return  taskId;
    }
    public  java.util.List<ScheduleCell> getSameHourTasks() {
        return sameHourTasks;
    }

    public  void setText(String text) {
        this.text =  text;
    }
    public void setBackgroundColor(int backgroundColor) {
        this.backgroundColor = backgroundColor;
    }
    public void setTextColor(int textColor) {
        this.textColor = textColor;
    }
    public  void setTime(String time) {
        this.time = time;
    }
    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }
    public  void setSameHourTasks(java.util.List<ScheduleCell> sameHourTasks) {
        this.sameHourTasks = sameHourTasks != null ? sameHourTasks : new java.util.ArrayList<>();
    }
}






