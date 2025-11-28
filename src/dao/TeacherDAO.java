package com.attendance_system.dao;

import com.attendance_system.db.DB;
import com.attendance_system.models.Teacher;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

import java.util.Scanner;

public class TeacherDAO {

    public Teacher login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM teachers WHERE username=? AND password=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new Teacher(rs.getInt("id"), rs.getString("username"), rs.getString("password"), rs.getString("full_name"));
        }
        return null;
    }

    public List<String> getSubjects(int teacherId) throws SQLException {
        List<String> subjects = new ArrayList<>();
        String sql = "SELECT id, subject_name FROM subjects WHERE teacher_id=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) subjects.add(rs.getInt("id") + " - " + rs.getString("subject_name"));
        }
        return subjects;
    }

    public List<String> getSections(int subjectId) throws SQLException {
        List<String> sections = new ArrayList<>();
        String sql = "SELECT id, section_name FROM sections WHERE subject_id=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) sections.add(rs.getInt("id") + " - " + rs.getString("section_name"));
        }
        return sections;
    }

    public List<String> getStudents(int sectionId) throws SQLException {
        List<String> students = new ArrayList<>();
        String sql = "SELECT id, name, student_id FROM students WHERE section_id=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sectionId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) students.add(rs.getInt("id") + " - " + rs.getString("name") + " (" + rs.getString("student_id") + ")");
        }
        return students;
    }

    public void markAttendance(int studentId, int subjectId, int sectionId, Date date, String status) throws SQLException {
        String sql = "INSERT INTO attendance (student_id, subject_id, section_id, date, status) " +
                "VALUES (?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE status=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            ps.setInt(3, sectionId);
            ps.setDate(4, date);
            ps.setString(5, status);
            ps.setString(6, status);
            ps.executeUpdate();
        }
    }

    public void markAttendanceIndividually(int subjectId, int sectionId, Date date, Scanner sc) throws SQLException {
        List<String> students = getStudents(sectionId);
        for (String student : students) {
            int studentId = Integer.parseInt(student.split(" - ")[0]);
            System.out.print("Mark attendance for " + student.split(" - ")[1] + " (P/A/L/E): ");
            String status = sc.nextLine().toUpperCase();
            markAttendance(studentId, subjectId, sectionId, date, status);
        }
        System.out.println("Attendance saved for " + date + ".");
    }

    public void markAttendanceBulk(int subjectId, int sectionId, Date date, Scanner sc) throws SQLException {
        System.out.print("Enter status for all students (P/A/L/E): ");
        String bulkStatus = sc.nextLine().toUpperCase();
        String sql = "INSERT INTO attendance (student_id, subject_id, section_id, date, status) " +
                "SELECT id, ?, ?, ?, ? FROM students WHERE section_id=? " +
                "ON DUPLICATE KEY UPDATE status=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            ps.setInt(2, sectionId);
            ps.setDate(3, date);
            ps.setString(4, bulkStatus);
            ps.setInt(5, sectionId);
            ps.setString(6, bulkStatus);
            int rows = ps.executeUpdate();
            System.out.println(rows + " students marked as " + bulkStatus + " successfully.");
        }
    }

    public void editAttendance(int subjectId, int sectionId, Date date, Scanner sc) throws SQLException {
        boolean editing = true;
        while (editing) {
            List<String> students = getStudents(sectionId);
            System.out.println("Select student to edit:");
            for (int i = 0; i < students.size(); i++) System.out.println((i + 1) + " - " + students.get(i));
            System.out.println("0 = Back");
            System.out.print("Enter student number to edit: ");
            int choice = Integer.parseInt(sc.nextLine());
            if (choice == 0) break;
            String[] parts = students.get(choice - 1).split(" - ");
            int studentId = Integer.parseInt(parts[0]);
            System.out.print("Enter new status for " + parts[1] + " (P/A/L/E): ");
            String newStatus = sc.nextLine().toUpperCase();
            markAttendance(studentId, subjectId, sectionId, date, newStatus);
            System.out.println("Attendance updated for " + parts[1] + " on " + date + ".");
            System.out.print("Edit another student? (y/n): ");
            String again = sc.nextLine().trim().toLowerCase();
            if (!again.equals("y")) editing = false;
        }
    }

    public void generateSectionSummary(int subjectId, int sectionId) throws SQLException {
        String sql = "SELECT status, COUNT(*) AS count FROM attendance WHERE subject_id=? AND section_id=? GROUP BY status";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            ps.setInt(2, sectionId);
            ResultSet rs = ps.executeQuery();

            Map<String, Integer> data = new HashMap<>();
            int total = 0;
            while (rs.next()) {
                String status = rs.getString("status");
                int count = rs.getInt("count");
                data.put(status, count);
                total += count;
            }

            System.out.println("\n--- Section Attendance Summary ---");
            System.out.println("Total records: " + total);
            for (Map.Entry<String, Integer> e : data.entrySet()) {
                double pct = total == 0 ? 0 : e.getValue() * 100.0 / total;
                System.out.printf("%s: %d (%.2f%%)%n", e.getKey(), e.getValue(), pct);
            }
            if (data.isEmpty()) System.out.println("No attendance records for this subject/section.");
        }
    }
}
