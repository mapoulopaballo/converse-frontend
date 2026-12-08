package com.example.myapplication;

public class TaskRequestDto {
    private String title;
    private String description;
    private String date;
    private String time;

    public TaskRequestDto(String title , String description , String date , String time) {
        this.title = title;
        this.description = description;
        this.date = date;
        this.time = date;
    }

    public String getTitle() {
        return title;
    }
    public String getDescription() {
        return description;
    }
    public String getDate() {
        return date;
    }
    public String getTime() {
        return time;
    }
}
