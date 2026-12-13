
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

@WebServlet("/sendStudentMessage")
public class SendStudentMessageServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

    	
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("index.html");
            return;
        }

        int studentId = (Integer) session.getAttribute("studentId");
        String message = request.getParameter("message");

        if (message == null || message.trim().isEmpty()) {
            response.sendRedirect("student-communication.html");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            String mentorQuery =
                    "SELECT mentor_id FROM mentor_assignments WHERE student_id = ?";

            try (PreparedStatement ps = con.prepareStatement(mentorQuery)) {

                ps.setInt(1, studentId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        int mentorId = rs.getInt("mentor_id");

                        String insertQuery =
                                "INSERT INTO messages " +
                                "(student_id, mentor_id, sender_role, message) " +
                                "VALUES (?, ?, ?, ?)";

                        try (PreparedStatement insertPs =
                                     con.prepareStatement(insertQuery)) {

                            insertPs.setInt(1, studentId);
                            insertPs.setInt(2, mentorId);
                            insertPs.setString(3, "student");
                            insertPs.setString(4, message.trim());

                            insertPs.executeUpdate();
                        }

                        response.sendRedirect("student-communication.html?sent=success");

                    } else {
                        response.sendRedirect("student-communication.html?error=noMentor");
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("student-communication.html?error=failed");
        }
    }
}
