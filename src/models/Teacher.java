package com.attendance_system.models;

public class Teacher {
    private int id;
    private String username;
    private String password;
    private String fullName;

    public Teacher(int id, String username, String password, String fullName) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
}
