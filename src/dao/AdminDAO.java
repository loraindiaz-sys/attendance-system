package com.attendance_system.dao;

import com.attendance_system.db.DB;
import com.attendance_system.models.Admin;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO {

    public Admin login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM admins WHERE username=? AND password=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new Admin(rs.getInt("id"), rs.getString("username"), rs.getString("password"));
        }
        return null;
    }

    public List<String> getAllTeachers() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT id, username, full_name FROM teachers";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getInt("id") + " - " + rs.getString("full_name") + " (" + rs.getString("username") + ")");
            }
        }
        return list;
    }

    public List<String> getAllStudents() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT id, student_id, name, section_id FROM students";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getInt("id") + " - " + rs.getString("name") + " (" + rs.getString("student_id") + ") - section:" + rs.getInt("section_id"));
            }
        }
        return list;
    }

    public void addTeacher(String username, String password, String fullName) throws SQLException {
        String sql = "INSERT INTO teachers (username, password, full_name) VALUES (?, ?, ?)";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, fullName);
            ps.executeUpdate();
        }
    }

    public void editTeacher(int id, String username, String password, String fullName) throws SQLException {
        String sql = "UPDATE teachers SET username=?, password=?, full_name=? WHERE id=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, fullName);
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    public void deleteTeacher(int id) throws SQLException {
        String sql = "DELETE FROM teachers WHERE id=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void addStudent(String studentId, String name, int sectionId, String password) throws SQLException {
        String sql = "INSERT INTO students (student_id, name, section_id, password) VALUES (?, ?, ?, ?)";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, name);
            ps.setInt(3, sectionId);
            ps.setString(4, password);
            ps.executeUpdate();
        }
    }

    public void editStudent(int id, String studentId, String name, int sectionId, String password) throws SQLException {
        String sql = "UPDATE students SET student_id=?, name=?, section_id=?, password=? WHERE id=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, name);
            ps.setInt(3, sectionId);
            ps.setString(4, password);
            ps.setInt(5, id);
            ps.executeUpdate();
        }
    }

    public void deleteStudent(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // View attendance for a section (optionally by date)
    public List<String> viewAttendanceBySection(int subjectId, int sectionId, Date date) throws SQLException {
        List<String> out = new ArrayList<>();
        String sql = "SELECT s.student_id, s.name, a.date, a.status " +
                "FROM attendance a JOIN students s ON a.student_id=s.id " +
                "WHERE a.subject_id=? AND a.section_id=?";
        if (date != null) sql += " AND a.date = ?";
        sql += " ORDER BY a.date DESC";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            ps.setInt(2, sectionId);
            if (date != null) ps.setDate(3, date);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                out.add(rs.getString("student_id") + " - " + rs.getString("name") + " | " + rs.getDate("date") + " -> " + rs.getString("status"));
            }
        }
        return out;
    }

    // View all attendance (optionally by date)
    public List<String> viewAllAttendance(Date date) throws SQLException {
        List<String> out = new ArrayList<>();
        String sql = "SELECT s.student_id, s.name, sub.subject_name, sec.section_name, a.date, a.status " +
                "FROM attendance a " +
                "JOIN students s ON a.student_id=s.id " +
                "JOIN subjects sub ON a.subject_id=sub.id " +
                "JOIN sections sec ON a.section_id=sec.id ";
        if (date != null) sql += "WHERE a.date = ? ";
        sql += "ORDER BY a.date DESC";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (date != null) ps.setDate(1, date);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                out.add(rs.getString("student_id") + " - " + rs.getString("name") + " | " +
                        rs.getString("subject_name") + " - " + rs.getString("section_name") + " | " +
                        rs.getDate("date") + " -> " + rs.getString("status"));
            }
        }
        return out;
    }
}