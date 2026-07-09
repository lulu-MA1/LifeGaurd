package com.example.lifegaurd.model;

public class ControlHeight {
    private String parent_email;
    private int numper_of_wrong, height;
    private boolean status1, vibration_door;

    public ControlHeight() {
    }

    public ControlHeight(String parent_email, int numper_of_wrong, int height, boolean status1, boolean vibration_door) {
        this.parent_email = parent_email;
        this.numper_of_wrong = numper_of_wrong;
        this.height = height;
        this.status1 = status1;
        this.vibration_door = vibration_door;
    }

    public String getParent_email() {
        return parent_email;
    }

    public void setParent_email(String parent_email) {
        this.parent_email = parent_email;
    }

    public long getNumper_of_wrong() {
        return numper_of_wrong;
    }

    public void setNumper_of_wrong(int numper_of_wrong) {
        this.numper_of_wrong = numper_of_wrong;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public boolean getStatus1() {
        return status1;
    }

    public void setStatus1(boolean status1) {
        this.status1 = status1;
    }

    public boolean isVibration_door() {
        return vibration_door;
    }

    public void setVibration_door(boolean vibration_door) {
        this.vibration_door = vibration_door;
    }
}
