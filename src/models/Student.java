package com.attendance_system.models;

public class Student {
    private int id;
    private String studentId;
    private String name;
    private int sectionId;
    private String password;

    public Student(int id, String studentId, String name, int sectionId, String password) {
        this.id = id;
        this.studentId = studentId;
        this.name = name;
        this.sectionId = sectionId;
        this.password = password;
    }

    public int getId() { return id; }
    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public int getSectionId() { return sectionId; }
}