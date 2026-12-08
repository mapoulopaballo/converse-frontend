package com.example.myapplication;

public class SmartTaskResponseDto {
    private String smartTitle;
    private String smartDescription;
    private String smartDate;
    private String smartTime;

    public SmartTaskResponseDto() {}

    public  SmartTaskResponseDto(String smartTitle , String smartDescription , String smartDate , String smartTime) {
        this.smartTitle = smartTitle;
        this.smartDescription =smartDescription;
        this.smartDate = smartDate;
        this.smartTime = smartTime;
    }

    public void setSmartTitle(String smartTitle) {
        this.smartTitle = smartTitle;
    }

    public void setSmartDescription(String smartDescription) {
        this.smartDescription = smartDescription;
    }

    public void setSmartDate(String smartDate) {
        this.smartDate = smartDate;
    }

    public void setSmartTime(String smartTime) {
        this.smartTime = smartTime;
    }

    public  String getSmartTitle() {
        return smartTitle;
    }

    public String getSmartDescription() {
        return smartDescription;
    }

    public String getSmartDate() {
        return smartDate;
    }

    public String getSmartTime() {
        return smartTime;
    }
}















