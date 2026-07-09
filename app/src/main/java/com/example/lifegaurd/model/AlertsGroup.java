package com.example.lifegaurd.model;

public class AlertsGroup {
    public static final int TYPE_DATE = 0;
    public static final int TYPE_NOTIFICATION = 1;

    private String date;
    private AlertData alertData;
    private int type;

    public AlertsGroup(String date) {
        this.date = date;
        this.type = TYPE_DATE;
    }

    public AlertsGroup(AlertData alertData) {
        this.alertData = alertData;
        this.type = TYPE_NOTIFICATION;
    }

    public String getDate() {
        return date;
    }

    public AlertData getNotification() {
        return alertData;
    }

    public int getType() {
        return type;
    }
}

