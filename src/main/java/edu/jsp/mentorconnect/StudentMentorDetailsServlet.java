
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

@WebServlet("/studentMentorDetails")
public class StudentMentorDetailsServlet extends HttpServlet {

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

            String query =
                    "SELECT m.name FROM mentors m " +
                    "JOIN mentor_assignments a ON m.mentor_id = a.mentor_id " +
                    "WHERE a.student_id = ?";

            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, studentId);

                try (ResultSet rs = ps.executeQuery()) {

                    java.io.PrintWriter out = response.getWriter();

                    if (rs.next()) {
                        out.println("<p>Assigned Mentor: <strong>"
                                + escapeHTML(rs.getString("name"))
                                + "</strong></p>");
                    } else {
                        out.println("<p>No mentor assigned yet.</p>");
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
