
package edu.jsp.mentorconnect;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/mentorMessages")
public class MentorMessagesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("mentorId") == null) {
            response.sendRedirect("index.html");
            return;
        }

        int mentorId = (Integer) session.getAttribute("mentorId");
        String studentValue = request.getParameter("studentId");

        response.setContentType("text/html;charset=UTF-8");

        try (Connection con = DBConnection.getConnection()) {

            String query;

            if (studentValue != null && !studentValue.isEmpty()) {
                query = "SELECT message, sent_at FROM messages " +
                        "WHERE mentor_id = ? AND student_id = ? " +
                        "AND sender_role = 'student' ORDER BY sent_at DESC";
            } else {
                query = "SELECT message, sent_at FROM messages " +
                        "WHERE mentor_id = ? AND sender_role = 'student' " +
                        "ORDER BY sent_at DESC";
            }

            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, mentorId);

                if (studentValue != null && !studentValue.isEmpty()) {
                    int studentId = Integer.parseInt(studentValue);

                    ps.setInt(2, studentId);
                }

                try (ResultSet rs = ps.executeQuery()) {

                    java.io.PrintWriter out = response.getWriter();

                    out.println("<!DOCTYPE html>");
                    out.println("<html><head><title>Messages from Students</title>");
                    out.println("<link rel='stylesheet' href='css/admin-dashboard.css'>");
                    out.println("</head><body>");

                    out.println("<div class='dashboard-header'>");
                    out.println("<h2>Messages from Students</h2>");
                    out.println("<button onclick=\"window.location.href='mentor-communication.html'\">Back</button>");
                    out.println("</div>");

                    out.println("<div class='dashboard-container'>");

                    boolean found = false;

                    while (rs.next()) {
                        found = true;

                        out.println("<div class='card'>");
                        out.println("<p>" + rs.getString("message") + "</p>");
                        out.println("<small>" + rs.getTimestamp("sent_at") + "</small>");
                        out.println("</div>");
                    }

                    if (!found) {
                        out.println("<div class='card'>");
                        out.println("<p>No messages from students yet.</p>");
                        out.println("</div>");
                    }

                    out.println("</div></body></html>");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Unable to load messages.");
        }
    }
}
