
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

@WebServlet("/saveProgress")
public class SaveProgressServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        response.setContentType("text/plain;charset=UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("role") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().println("Please login again.");
            return;
        }

        String role = (String) session.getAttribute("role");

        if (!"student".equals(role) && !"mentor".equals(role)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().println("Access denied.");
            return;
        }

        try {

            int semester = Integer.parseInt(
                    request.getParameter("semester"));

            String subject = request.getParameter("subject");

            double universityMarks = Double.parseDouble(
                    request.getParameter("universityMarks"));

            double internalMarks = Double.parseDouble(
                    request.getParameter("internalMarks"));

            // Validate marks
            if (semester < 1 || semester > 6 ||
                subject == null || subject.trim().isEmpty() ||
                !Double.isFinite(universityMarks) ||
                !Double.isFinite(internalMarks) ||
                universityMarks < 0 || universityMarks > 75 ||
                internalMarks < 0 || internalMarks > 25) {

                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("Invalid marks details.");
                return;
            }

            // Calculate subject total automatically
            double totalMarks = universityMarks + internalMarks;

            int studentId;

            if ("student".equals(role)) {

                if (session.getAttribute("studentId") == null) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().println("Student session missing.");
                    return;
                }

                studentId = (Integer) session.getAttribute("studentId");

            } else {

                String studentIdParam = request.getParameter("studentId");

                if (studentIdParam == null) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    response.getWriter().println("Student ID is required.");
                    return;
                }

                studentId = Integer.parseInt(studentIdParam);

                if (session.getAttribute("mentorId") == null) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().println("Mentor session missing.");
                    return;
                }
            }

            try (Connection con = DBConnection.getConnection()) {

                // Mentor can edit only assigned students' marks.
                if ("mentor".equals(role)) {

                    String checkQuery =
                            "SELECT assignment_id FROM mentor_assignments " +
                            "WHERE student_id = ? AND mentor_id = ?";

                    try (PreparedStatement checkPs =
                            con.prepareStatement(checkQuery)) {

                        checkPs.setInt(1, studentId);
                        checkPs.setInt(2,
                                (Integer) session.getAttribute("mentorId"));

                        try (ResultSet rs = checkPs.executeQuery()) {

                            if (!rs.next()) {
                                response.setStatus(
                                        HttpServletResponse.SC_FORBIDDEN);

                                response.getWriter().println(
                                        "You cannot edit this student's marks.");
                                return;
                            }
                        }
                    }
                }

                String query =
                        "INSERT INTO student_marks " +
                        "(student_id, semester_number, subject_name, " +
                        "university_marks, internal_marks, " +
                        "marks_obtained, max_marks, verification_status, " +
                        "verified_by, verified_at) " +
                        "VALUES (?, ?, ?, ?, ?, ?, 100, 'Pending', NULL, NULL) " +
                        "ON DUPLICATE KEY UPDATE " +
                        "university_marks = VALUES(university_marks), " +
                        "internal_marks = VALUES(internal_marks), " +
                        "marks_obtained = VALUES(marks_obtained), " +
                        "max_marks = 100, " +
                        "verification_status = 'Pending', " +
                        "verified_by = NULL, verified_at = NULL";

                try (PreparedStatement ps = con.prepareStatement(query)) {

                    ps.setInt(1, studentId);
                    ps.setInt(2, semester);
                    ps.setString(3, subject.trim());
                    ps.setDouble(4, universityMarks);
                    ps.setDouble(5, internalMarks);
                    ps.setDouble(6, totalMarks);

                    int result = ps.executeUpdate();

                    if (result > 0) {
                        response.getWriter().println(
                                "Marks saved successfully!\n" +
                                "University Exam: " + universityMarks + "/75\n" +
                                "Internal: " + internalMarks + "/25\n" +
                                "Total: " + totalMarks + "/100");
                    } else {
                        response.setStatus(
                                HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                        response.getWriter().println("Unable to save marks.");
                    }
                }
            }

        } catch (NumberFormatException e) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Enter valid numeric values.");

        } catch (Exception e) {

            e.printStackTrace();
            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Something went wrong!");
        }
    }
}
