
package edu.jsp.mentorconnect;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/mentorProgress")
public class MentorProgressServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            !"mentor".equals(session.getAttribute("role")) ||
            session.getAttribute("mentorId") == null) {

            response.sendRedirect("index.html");
            return;
        }

        int mentorId = (Integer) session.getAttribute("mentorId");

        response.setContentType("application/json;charset=UTF-8");

        String query =
                "SELECT s.student_id, s.name AS student_name, " +
                "sm.mark_id, sm.semester_number, sm.subject_name, " +
                "sm.university_marks, sm.internal_marks, " +
                "sm.marks_obtained, sm.max_marks, " +
                "sm.verification_status " +
                "FROM mentor_assignments ma " +
                "JOIN students s ON ma.student_id = s.student_id " +
                "LEFT JOIN student_marks sm ON sm.student_id = s.student_id " +
                "WHERE ma.mentor_id = ? " +
                "ORDER BY s.name, sm.semester_number, sm.subject_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, mentorId);

            try (ResultSet rs = ps.executeQuery()) {

                PrintWriter out = response.getWriter();

                out.print("[");

                boolean first = true;

                while (rs.next()) {

                    if (!first) {
                        out.print(",");
                    }

                    first = false;

                    out.print("{");

                    out.print("\"studentId\":" +
                            rs.getInt("student_id") + ",");

                    out.print("\"studentName\":\"" +
                            jsonEscape(rs.getString("student_name")) + "\",");

                    int markId = rs.getInt("mark_id");
                    boolean noMark = rs.wasNull();

                    if (noMark) {

                        out.print("\"markId\":null,");
                        out.print("\"semester\":null,");
                        out.print("\"subject\":null,");
                        out.print("\"universityMarks\":null,");
                        out.print("\"internalMarks\":null,");
                        out.print("\"marks\":null,");
                        out.print("\"maxMarks\":null,");
                        out.print("\"status\":null");

                    } else {

                        out.print("\"markId\":" + markId + ",");

                        out.print("\"semester\":" +
                                rs.getInt("semester_number") + ",");

                        out.print("\"subject\":\"" +
                                jsonEscape(rs.getString("subject_name")) + "\",");

                        out.print("\"universityMarks\":" +
                                rs.getBigDecimal("university_marks") + ",");

                        out.print("\"internalMarks\":" +
                                rs.getBigDecimal("internal_marks") + ",");

                        out.print("\"marks\":" +
                                rs.getBigDecimal("marks_obtained") + ",");

                        out.print("\"maxMarks\":" +
                                rs.getBigDecimal("max_marks") + ",");

                        out.print("\"status\":\"" +
                                jsonEscape(rs.getString("verification_status")) +
                                "\"");
                    }

                    out.print("}");
                }

                out.print("]");
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            response.getWriter().print(
                    "{\"error\":\"Unable to fetch student progress\"}");
        }
    }

    private String jsonEscape(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }
}
