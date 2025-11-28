package com.attendance_system.models;

public class Subject {
    private int id;
    private int teacherId;
    private String subjectName;

    public Subject(int id, int teacherId, String subjectName) {
        this.id = id;
        this.teacherId = teacherId;
        this.subjectName = subjectName;
    }

    // Getters
    public int getId() { return id; }
    public int getTeacherId() { return teacherId; }
    public String getSubjectName() { return subjectName; }
}
