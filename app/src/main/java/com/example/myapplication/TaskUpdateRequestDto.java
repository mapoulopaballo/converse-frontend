package com.example.myapplication;

public class TaskUpdateRequestDto {
    private String title;
    private String reminderTime;

    public TaskUpdateRequestDto() {}

    public TaskUpdateRequestDto(String title , String reminderTime) {
        this.title = title;
        this.reminderTime = reminderTime;
    }

    public String getTitle() {
        return title;
    }

    public String getReminderTime() {
        return  reminderTime;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setReminderTime(String reminderTime) {
        this.reminderTime = reminderTime;
    }
}











