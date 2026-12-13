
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

@WebServlet("/sendMentorMessage")
public class SendMentorMessageServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("mentorId") == null) {
            response.sendRedirect("index.html");
            return;
        }

        int mentorId = (Integer) session.getAttribute("mentorId");
        String studentValue = request.getParameter("studentId");
        String message = request.getParameter("message");

        if (studentValue == null || message == null ||
                message.trim().isEmpty()) {
            response.sendRedirect("mentor-communication.html?error=invalid");
            return;
        }

        try {
            int studentId = Integer.parseInt(studentValue);

            try (Connection con = DBConnection.getConnection()) {

                String checkQuery =
                        "SELECT * FROM mentor_assignments " +
                        "WHERE student_id = ? AND mentor_id = ?";

                try (PreparedStatement checkPs =
                             con.prepareStatement(checkQuery)) {

                    checkPs.setInt(1, studentId);
                    checkPs.setInt(2, mentorId);

                    try (ResultSet rs = checkPs.executeQuery()) {

                        if (rs.next()) {

                            String insertQuery =
                                    "INSERT INTO messages " +
                                    "(student_id, mentor_id, sender_role, message) " +
                                    "VALUES (?, ?, ?, ?)";

                            try (PreparedStatement insertPs =
                                         con.prepareStatement(insertQuery)) {

                                insertPs.setInt(1, studentId);
                                insertPs.setInt(2, mentorId);
                                insertPs.setString(3, "mentor");
                                insertPs.setString(4, message.trim());

                                insertPs.executeUpdate();
                            }

                            response.sendRedirect(
                                    "mentor-communication.html?sent=success");

                        } else {
                            response.sendRedirect(
                                    "mentor-communication.html?error=invalidStudent");
                        }
                    }
                }
            }

        } catch (NumberFormatException e) {
            response.sendRedirect("mentor-communication.html?error=invalid");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("mentor-communication.html?error=failed");
        }
    }
}
