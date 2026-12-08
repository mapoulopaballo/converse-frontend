package com.example.myapplication;

public class WebSocketMessageDto {
    private String type;
    private String text;
    private SmartTaskResponseDto taskData;

    public WebSocketMessageDto() {}

    public WebSocketMessageDto(String type , String text, SmartTaskResponseDto taskData) {
        this.type = type;
        this.text = text;
        this.taskData = taskData;
    }

    public void setType(String  type) {
        this.type = type;
    }

    public void setText(String text) {
        this.text = text;
    }

    public  void setTaskData(SmartTaskResponseDto taskData) {
        this.taskData = taskData;
    }

    public String getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    public SmartTaskResponseDto getTaskData() {
        return taskData;
    }
}










