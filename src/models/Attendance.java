package com.attendance_system.models;

import java.sql.Date;

public class Attendance {
    private int id;
    private int studentId;
    private int subjectId;
    private int sectionId;
    private Date date;
    private String status; // P/A/L/E

    public Attendance(int id, int studentId, int subjectId, int sectionId, Date date, String status) {
        this.id = id;
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.sectionId = sectionId;
        this.date = date;
        this.status = status;
    }

    // Getters
    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getSubjectId() { return subjectId; }
    public int getSectionId() { return sectionId; }
    public Date getDate() { return date; }
    public String getStatus() { return status; }
}