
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

@WebServlet("/mentorStudentList")
public class MentorStudentListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("mentorId") == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        int mentorId = (Integer) session.getAttribute("mentorId");

        response.setContentType("text/html;charset=UTF-8");

        try (Connection con = DBConnection.getConnection()) {

            String query =
                    "SELECT s.student_id, s.name " +
                    "FROM students s " +
                    "JOIN mentor_assignments a " +
                    "ON s.student_id = a.student_id " +
                    "WHERE a.mentor_id = ?";

            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, mentorId);

                try (ResultSet rs = ps.executeQuery()) {

                    java.io.PrintWriter out = response.getWriter();

                    while (rs.next()) {

                        int studentId = rs.getInt("student_id");
                        String studentName = rs.getString("name");

                        out.println("<option value='" + studentId + "'>"
                                + escapeHTML(studentName)
                                + "</option>");
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private String escapeHTML(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}
