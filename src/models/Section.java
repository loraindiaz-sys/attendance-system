package com.attendance_system.models;

public class Section {
    private int id;
    private int subjectId;
    private String sectionName;

    public Section(int id, int subjectId, String sectionName) {
        this.id = id;
        this.subjectId = subjectId;
        this.sectionName = sectionName;
    }

    // Getters
    public int getId() { return id; }
    public int getSubjectId() { return subjectId; }
    public String getSectionName() { return sectionName; }
}