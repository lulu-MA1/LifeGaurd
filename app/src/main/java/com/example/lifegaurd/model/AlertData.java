package com.example.lifegaurd.model;
//
//public class AlertData {
//    private String message, time, date;
//
//    public AlertData() {
//    }
//
//    public AlertData(String message, String time, String date) {
//        this.message = message;
//        this.time = time;
//        this.date = date;
//    }
//
//    public String getMessage() {
//        return message;
//    }
//
//    public void setMessage(String message) {
//        this.message = message;
//    }
//
//    public String getTime() {
//        return time;
//    }
//
//    public void setTime(String time) {
//        this.time = time;
//    }
//
//    public String getDate() {
//        return date;
//    }
//
//    public void setDate(String date) {
//        this.date = date;
//    }
//
//
//}
//



public class AlertData {
    private String message;
    private String date;
    private String time;

    // No-argument constructor for Firestore
    public AlertData() { }

    // Parameterized constructor
    public AlertData(String message, String date, String time) {
        this.message = message;
        this.date = date;
        this.time = time;
    }

    // Getter and setter methods
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}
