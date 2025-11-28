package com.attendance_system.dao;

import com.attendance_system.db.DB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    // Mark attendance for a student
    public static void markAttendance(int studentId, int subjectId, int sectionId, String status, Date date) {
        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO attendance (student_id, subject_id, section_id, date, status) VALUES (?,?,?,?,?) " +
                    "ON DUPLICATE KEY UPDATE status=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            ps.setInt(3, sectionId);
            ps.setDate(4, date);
            ps.setString(5, status);
            ps.setString(6, status);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // Get all attendance for a student
    public static List<String> getStudentAttendance(int studentId) {
        List<String> records = new ArrayList<>();
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT s.name, sub.subject_name, sec.section_name, a.date, a.status FROM attendance a " +
                    "JOIN students s ON a.student_id=s.id " +
                    "JOIN subjects sub ON a.subject_id=sub.id " +
                    "JOIN sections sec ON a.section_id=sec.id " +
                    "WHERE a.student_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                records.add(rs.getString("name") + " | " + rs.getString("subject_name") + " | " +
                        rs.getString("section_name") + " | " + rs.getDate("date") + " | " + rs.getString("status"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return records;
    }
}