package com.attendance_system.main;

import com.attendance_system.dao.AdminDAO;
import com.attendance_system.dao.StudentDAO;
import com.attendance_system.dao.TeacherDAO;
import com.attendance_system.models.Admin;
import com.attendance_system.models.Student;
import com.attendance_system.models.Teacher;

import java.sql.Date;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        AdminDAO adminDAO = new AdminDAO();
        TeacherDAO teacherDAO = new TeacherDAO();
        StudentDAO studentDAO = new StudentDAO();

        System.out.println("=== Attendance System ===");

        while (true) {
            System.out.println("\nSelect Role: 1=Admin 2=Teacher 3=Student 0=Exit");
            int role = Integer.parseInt(sc.nextLine());

            if (role == 0) {
                System.out.println("System closed.");
                break;
            }

            try {
                if (role == 1) { // ADMIN
                    System.out.print("Username: ");
                    String aUser = sc.nextLine();
                    System.out.print("Password: ");
                    String aPass = sc.nextLine();
                    Admin admin = adminDAO.login(aUser, aPass);
                    if (admin == null) {
                        System.out.println("Invalid login.");
                        continue;
                    }
                    System.out.println("Admin Login Successful.");

                    boolean aRunning = true;
                    while (aRunning) {
                        System.out.println("\nAdmin Menu:");
                        System.out.println("1 = View Teachers");
                        System.out.println("2 = View Students");
                        System.out.println("3 = Add Teacher");
                        System.out.println("4 = Edit Teacher");
                        System.out.println("5 = Delete Teacher");
                        System.out.println("6 = Add Student");
                        System.out.println("7 = Edit Student");
                        System.out.println("8 = Delete Student");
                        System.out.println("9 = View Attendance by Section");
                        System.out.println("10 = View All Attendance (option date)");
                        System.out.println("0 = Logout");
                        System.out.print("Choice: ");
                        int aChoice = Integer.parseInt(sc.nextLine());
                        switch (aChoice) {
                            case 1:
                                adminDAO.getAllTeachers().forEach(System.out::println);
                                break;
                            case 2:
                                adminDAO.getAllStudents().forEach(System.out::println);
                                break;
                            case 3:
                                System.out.print("Username: "); String tUser = sc.nextLine();
                                System.out.print("Password: "); String tPass = sc.nextLine();
                                System.out.print("Full Name: "); String tName = sc.nextLine();
                                adminDAO.addTeacher(tUser, tPass, tName);
                                System.out.println("Teacher added.");
                                break;
                            case 4:
                                System.out.print("Teacher DB id to edit: "); int teid = Integer.parseInt(sc.nextLine());
                                System.out.print("New Username: "); String newTuser = sc.nextLine();
                                System.out.print("New Password: "); String newTpass = sc.nextLine();
                                System.out.print("New Full Name: "); String newTname = sc.nextLine();
                                adminDAO.editTeacher(teid, newTuser, newTpass, newTname);
                                System.out.println("Teacher updated.");
                                break;
                            case 5:
                                System.out.print("Teacher DB id to delete: "); int td = Integer.parseInt(sc.nextLine());
                                adminDAO.deleteTeacher(td);
                                System.out.println("Teacher deleted.");
                                break;
                            case 6:
                                System.out.print("Student ID: "); String sId = sc.nextLine();
                                System.out.print("Name: "); String sName = sc.nextLine();
                                System.out.print("Section ID: "); int secId = Integer.parseInt(sc.nextLine());
                                System.out.print("Password: "); String sPass = sc.nextLine();
                                adminDAO.addStudent(sId, sName, secId, sPass);
                                System.out.println("Student added.");
                                break;
                            case 7:
                                System.out.print("Student DB id to edit: "); int sid = Integer.parseInt(sc.nextLine());
                                System.out.print("New Student ID: "); String newSid = sc.nextLine();
                                System.out.print("New Name: "); String newSname = sc.nextLine();
                                System.out.print("New Section ID: "); int newSec = Integer.parseInt(sc.nextLine());
                                System.out.print("New Password: "); String newSpass = sc.nextLine();
                                adminDAO.editStudent(sid, newSid, newSname, newSec, newSpass);
                                System.out.println("Student updated.");
                                break;
                            case 8:
                                System.out.print("Student DB id to delete: "); int sd = Integer.parseInt(sc.nextLine());
                                adminDAO.deleteStudent(sd);
                                System.out.println("Student deleted.");
                                break;
                            case 9:
                                System.out.print("Subject ID: "); int sub = Integer.parseInt(sc.nextLine());
                                System.out.print("Section ID: "); int se = Integer.parseInt(sc.nextLine());
                                System.out.print("Enter date (yyyy-mm-dd) or press Enter for all: "); String dIn = sc.nextLine();
                                Date d = dIn.isEmpty() ? null : Date.valueOf(dIn);
                                adminDAO.viewAttendanceBySection(sub, se, d).forEach(System.out::println);
                                break;
                            case 10:
                                System.out.print("Enter date (yyyy-mm-dd) or press Enter for all: "); String dAll = sc.nextLine();
                                Date dd = dAll.isEmpty() ? null : Date.valueOf(dAll);
                                adminDAO.viewAllAttendance(dd).forEach(System.out::println);
                                break;
                            case 0:
                                aRunning = false;
                                break;
                            default:
                                System.out.println("Invalid choice.");
                        }
                    }
                } else if (role == 2) { // TEACHER
                    System.out.print("Username: ");
                    String username = sc.nextLine();
                    System.out.print("Password: ");
                    String password = sc.nextLine();
                    Teacher teacher = teacherDAO.login(username, password);
                    if (teacher == null) {
                        System.out.println("Invalid login.");
                        continue;
                    }
                    System.out.println("Teacher Login Successful.");

                    System.out.print("Enter date for attendance (yyyy-mm-dd) or press Enter for today: ");
                    String inputDate = sc.nextLine();
                    Date date = inputDate.isEmpty() ? new Date(System.currentTimeMillis()) : Date.valueOf(inputDate);

                    boolean tRunning = true;
                    while (tRunning) {
                        List<String> subjects = teacherDAO.getSubjects(teacher.getId());
                        System.out.println("\nYour Subjects:");
                        for (int i = 0; i < subjects.size(); i++) System.out.println((i + 1) + " - " + subjects.get(i));
                        System.out.print("Select subject number (0 to logout): ");
                        int sChoice = Integer.parseInt(sc.nextLine());
                        if (sChoice == 0) break;
                        int subjectId = Integer.parseInt(subjects.get(sChoice - 1).split(" - ")[0]);

                        List<String> sections = teacherDAO.getSections(subjectId);
                        System.out.println("\nSections:");
                        for (int i = 0; i < sections.size(); i++) System.out.println((i + 1) + " - " + sections.get(i));
                        System.out.print("Select section number (0 to go back): ");
                        int secChoice = Integer.parseInt(sc.nextLine());
                        if (secChoice == 0) continue;
                        int sectionId = Integer.parseInt(sections.get(secChoice - 1).split(" - ")[0]);

                        System.out.println("\nOptions:");
                        System.out.println("1 = Mark Attendance Individually");
                        System.out.println("2 = Bulk Mark Attendance for Section");
                        System.out.println("3 = Edit Attendance");
                        System.out.println("4 = Generate Section Summary");
                        System.out.println("0 = Back");
                        System.out.print("Choice: ");
                        int choice = Integer.parseInt(sc.nextLine());
                        switch (choice) {
                            case 1:
                                teacherDAO.markAttendanceIndividually(subjectId, sectionId, date, sc);
                                break;
                            case 2:
                                teacherDAO.markAttendanceBulk(subjectId, sectionId, date, sc);
                                break;
                            case 3:
                                teacherDAO.editAttendance(subjectId, sectionId, date, sc);
                                break;
                            case 4:
                                teacherDAO.generateSectionSummary(subjectId, sectionId);
                                break;
                            case 0:
                                break;
                            default:
                                System.out.println("Invalid option.");
                        }
                    }
                } else if (role == 3) { // STUDENT
                    System.out.print("Student ID: ");
                    String sId = sc.nextLine();
                    System.out.print("Password: ");
                    String sPass = sc.nextLine();
                    Student student = studentDAO.login(sId, sPass);
                    if (student == null) {
                        System.out.println("Invalid login.");
                        continue;
                    }
                    System.out.println("Student Login Successful.");

                    boolean stRunning = true;
                    while (stRunning) {
                        System.out.println("\nOptions:");
                        System.out.println("1 = View Attendance");
                        System.out.println("2 = Generate Summary");
                        System.out.println("0 = Logout");
                        System.out.print("Choice: ");
                        int choice = Integer.parseInt(sc.nextLine());
                        switch (choice) {
                            case 1:
                                System.out.print("Enter date to view attendance (yyyy-mm-dd) or press Enter for all: ");
                                String dateInput = sc.nextLine();
                                Date viewDate = dateInput.isEmpty() ? null : Date.valueOf(dateInput);
                                studentDAO.viewAttendance(student.getId(), viewDate).forEach(System.out::println);
                                break;
                            case 2:
                                studentDAO.generateSummary(student.getId());
                                break;
                            case 0:
                                stRunning = false;
                                break;
                            default:
                                System.out.println("Invalid choice.");
                        }
                    }
                } else {
                    System.out.println("Invalid role selected.");
                }
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("An error occurred: " + e.getMessage());
            }
        }

        sc.close();
    }
}