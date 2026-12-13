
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

@WebServlet("/studentProgress")
public class StudentProgressServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("studentId") == null) {

            response.sendRedirect("index.html");
            return;
        }

        int studentId = (Integer) session.getAttribute("studentId");

        response.setContentType("application/json;charset=UTF-8");

        String query =
                "SELECT mark_id, semester_number, subject_name, " +
                "university_marks, internal_marks, " +
                "marks_obtained, max_marks, verification_status " +
                "FROM student_marks " +
                "WHERE student_id = ? " +
                "ORDER BY semester_number, subject_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                PrintWriter out = response.getWriter();

                out.print("[");

                boolean first = true;

                while (rs.next()) {

                    if (!first) {
                        out.print(",");
                    }

                    first = false;

                    String subject = rs.getString("subject_name");

                    subject = subject.replace("\\", "\\\\")
                                     .replace("\"", "\\\"")
                                     .replace("\n", "\\n")
                                     .replace("\r", "\\r");

                    out.print("{");

                    out.print("\"markId\":" +
                            rs.getInt("mark_id") + ",");

                    out.print("\"semester\":" +
                            rs.getInt("semester_number") + ",");

                    out.print("\"subject\":\"" + subject + "\",");

                    out.print("\"universityMarks\":" +
                            rs.getBigDecimal("university_marks") + ",");

                    out.print("\"internalMarks\":" +
                            rs.getBigDecimal("internal_marks") + ",");

                    out.print("\"marks\":" +
                            rs.getBigDecimal("marks_obtained") + ",");

                    out.print("\"maxMarks\":" +
                            rs.getBigDecimal("max_marks") + ",");

                    out.print("\"status\":\"" +
                            rs.getString("verification_status") + "\"");

                    out.print("}");
                }

                out.print("]");
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            response.getWriter().print(
                    "{\"error\":\"Unable to fetch marks\"}");
        }
    }
}
