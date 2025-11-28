package com.attendance_system.dao;

import com.attendance_system.db.DB;
import com.attendance_system.models.Student;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class StudentDAO {

    public Student login(String studentId, String password) throws SQLException {
        String sql = "SELECT * FROM students WHERE student_id=? AND password=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Student(
                        rs.getInt("id"),
                        rs.getString("student_id"),
                        rs.getString("name"),
                        rs.getInt("section_id"),
                        rs.getString("password")
                );
            }
        }
        return null;
    }

    public List<String> viewAttendance(int studentId, Date date) throws SQLException {
        List<String> records = new ArrayList<>();

        String sql = "SELECT a.date, a.status, s.subject_name, sec.section_name " +
                "FROM attendance a " +
                "JOIN subjects s ON a.subject_id = s.id " +
                "JOIN sections sec ON a.section_id = sec.id " +
                "WHERE a.student_id = ?";

        if (date != null) {
            sql += " AND a.date = ?";
        }

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            if (date != null) ps.setDate(2, date);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                records.add(
                        "Date: " + rs.getDate("date")
                                + ", Status: " + rs.getString("status")
                                + ", Subject: " + rs.getString("subject_name")
                                + ", Section: " + rs.getString("section_name")
                );
            }
        }

        if (records.isEmpty()) records.add("No attendance records found.");

        return records;
    }

    public void generateSummary(int studentId) throws SQLException {
        String sql = "SELECT status, COUNT(*) AS count FROM attendance WHERE student_id=? GROUP BY status";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            Map<String, Integer> data = new HashMap<>();
            int total = 0;
            while (rs.next()) {
                String status = rs.getString("status");
                int count = rs.getInt("count");
                data.put(status, count);
                total += count;
            }

            System.out.println("\n--- Student Attendance Summary ---");
            if (data.isEmpty()) {
                System.out.println("No attendance records found.");
                return;
            }
            for (Map.Entry<String, Integer> e : data.entrySet()) {
                double pct = total == 0 ? 0 : e.getValue() * 100.0 / total;
                System.out.printf("%s: %d (%.2f%%)%n", e.getKey(), e.getValue(), pct);
            }
        }
    }
}