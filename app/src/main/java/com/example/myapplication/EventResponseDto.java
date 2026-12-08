package com.example.myapplication;

import java.time.LocalDate;
import java.time.LocalTime;

public class EventResponseDto {
    private Long taskId;
    private String title;
    private String scheduledAt;
    private String reminderTime;

    public EventResponseDto() {}

    public EventResponseDto(Long taskId , String title , String scheduledAt , String reminderTime) {
        this.taskId = taskId;
        this.title = title;
        this.scheduledAt = scheduledAt;
        this.reminderTime = reminderTime;
    }

    public String getTitle() {
        return title;
    }

    public String getScheduledAt() {
        return scheduledAt;
    }

    public String  getReminderTime() {
        return reminderTime;
    }
    public Long getTaskId() {
        return taskId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setScheduledAt(String scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public void setReminderTime(String reminderTime) {
        this.reminderTime = reminderTime;
    }
    public void  satTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public LocalDate getParsedScheduledAt() {
        return (scheduledAt != null && !scheduledAt.isEmpty()) ? LocalDate.parse(scheduledAt) : null;
    }

    public LocalTime getParsedReminderTime() {
        return (reminderTime != null && !reminderTime.isEmpty()) ? LocalTime.parse(reminderTime) : null;
    }

    public void setParsedScheduledAt(LocalDate date) {
        this.scheduledAt = (date != null) ? date.toString() : null;
    }

    public void setParsedReminderTime(LocalTime time) {
        this.reminderTime = (time != null) ? time.toString() : null;
    }
}










