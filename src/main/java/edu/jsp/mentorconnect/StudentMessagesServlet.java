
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

@WebServlet("/studentMessages")
public class StudentMessagesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("index.html");
            return;
        }

        int studentId = (Integer) session.getAttribute("studentId");

        response.setContentType("text/html;charset=UTF-8");

        try (Connection con = DBConnection.getConnection()) {

        	String query = "SELECT sender_role, message, sent_at FROM messages " +
                    "WHERE student_id = ? AND sender_role = 'mentor' " +
                    "ORDER BY sent_at ASC";

            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, studentId);

                try (ResultSet rs = ps.executeQuery()) {

                    java.io.PrintWriter out = response.getWriter();

                    out.println("<!DOCTYPE html>");
                    out.println("<html><head><title>Messages from Mentor</title>");
                    out.println("<link rel='stylesheet' href='css/admin-dashboard.css'>");
                    out.println("</head><body>");

                    out.println("<div class='dashboard-header'>");
                    out.println("<h2>Messages from Mentor</h2>");
                    out.println("<button onclick=\"window.location.href='student-communication.html'\">Back</button>");
                    out.println("</div>");

                    out.println("<div class='dashboard-container'>");

                    boolean found = false;

                    while (rs.next()) {
                        found = true;

                        out.println("<div class='card'>");
                        out.println("<p><b>" + rs.getString("sender_role") + "</b></p>");
                        out.println("<p>" + rs.getString("message") + "</p>");
                        out.println("<small>" + rs.getTimestamp("sent_at") + "</small>");
                        out.println("</div>");
                    }

                    if (!found) {
                        out.println("<div class='card'>");
                        out.println("<p>No messages from your mentor yet.</p>");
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
