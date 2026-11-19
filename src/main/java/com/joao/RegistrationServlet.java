package com.joao;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet("/RegistrationServlet")
public class RegistrationServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/NJIT?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    @Override
    public void init() throws ServletException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ServletException("MySQL JDBC Driver not found", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String actionType = request.getParameter("actionType");

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>NJIT Registration System - Response</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; background-color: #f4f6f8; display: flex; justify-content: center; align-items: center; min-height: 100vh; margin: 0; }");
        out.println(".card { background: #ffffff; padding: 35px 30px; border-radius: 8px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); width: 480px; text-align: center; }");
        out.println("h2 { color: #d22630; margin-top: 0; }");
        out.println(".error { color: #d9534f; font-weight: bold; margin: 15px 0; font-size: 16px; }");
        out.println(".success { color: #28a745; font-weight: bold; margin: 15px 0; font-size: 16px; }");
        out.println("table { width: 100%; border-collapse: collapse; margin-top: 20px; text-align: left; }");
        out.println("th, td { padding: 10px 12px; border: 1px solid #ddd; }");
        out.println("th { background-color: #f8f9fa; color: #333; }");
        out.println(".btn-back { display: inline-block; margin-top: 25px; padding: 9px 18px; background-color: #d22630; color: #fff; text-decoration: none; border-radius: 4px; font-weight: bold; }");
        out.println(".btn-back:hover { background-color: #a81c24; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='card'>");
        out.println("<h2>NJIT Registration System</h2>");

        if ("search".equalsIgnoreCase(actionType)) {
            handleCourseSearch(request, out);
        } else if ("register".equalsIgnoreCase(actionType)) {
            handleCourseRegistration(request, out);
        } else {
            out.println("<p class='error'>Invalid request type.</p>");
        }

        out.println("<a href='registration.html' class='btn-back'>Back to Form</a>");
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
        out.close();
    }

    private void handleCourseSearch(HttpServletRequest request, PrintWriter out) {
        String semester = request.getParameter("semester");

        if (semester == null || semester.trim().isEmpty() || "select semester".equalsIgnoreCase(semester.trim())) {
            out.println("<p class='error'>Please select a valid Semester (Fall2025 or Spring2026).</p>");
            return;
        }

        String sql = "SELECT CourseID, Semester, CourseName FROM Courses WHERE Semester = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, semester.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.isBeforeFirst()) {
                    out.println("<p class='error'>No courses found for semester " + semester + ".</p>");
                } else {
                    out.println("<h3>Available Courses - " + semester + "</h3>");
                    out.println("<table>");
                    out.println("<tr><th>Course ID</th><th>Semester</th><th>Course Name</th></tr>");
                    while (rs.next()) {
                        out.println("<tr>");
                        out.println("<td>" + rs.getString("CourseID") + "</td>");
                        out.println("<td>" + rs.getString("Semester") + "</td>");
                        out.println("<td>" + rs.getString("CourseName") + "</td>");
                        out.println("</tr>");
                    }
                    out.println("</table>");
                }
            }
        } catch (SQLException e) {
            out.println("<p class='error'>Database error occurred: " + e.getMessage() + "</p>");
        }
    }

    private void handleCourseRegistration(HttpServletRequest request, PrintWriter out) {
        String courseID = request.getParameter("courseID");
        String semester = request.getParameter("semester");

        boolean isCourseMissing = (courseID == null || courseID.trim().isEmpty());
        boolean isSemesterMissing = (semester == null || semester.trim().isEmpty());

        if (isCourseMissing || isSemesterMissing) {
            if (isCourseMissing && isSemesterMissing) {
                out.println("<p class='error'>Please enter both CourseID and Semester.</p>");
            } else if (isCourseMissing) {
                out.println("<p class='error'>Please enter CourseID.</p>");
            } else {
                out.println("<p class='error'>Please enter Semester.</p>");
            }
            return;
        }

        String sql = "SELECT CourseName, Semester FROM Courses WHERE UPPER(CourseID) = UPPER(?) AND UPPER(Semester) = UPPER(?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, courseID.trim());
            ps.setString(2, semester.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String courseName = rs.getString("CourseName");
                    String dbSemester = rs.getString("Semester");
                    out.println("<p class='success'>You are registered in " + courseName + " for " + dbSemester + ".</p>");
                } else {
                    out.println("<p class='error'>The course is not offered.</p>");
                }
            }
        } catch (SQLException e) {
            out.println("<p class='error'>Database error occurred: " + e.getMessage() + "</p>");
        }
    }
}
