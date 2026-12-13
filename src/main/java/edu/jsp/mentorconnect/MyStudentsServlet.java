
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

@WebServlet("/myStudents")
public class MyStudentsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        response.setContentType("text/html");

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.getWriter().println("Session is NULL!");
            return;
        }

        if (session.getAttribute("mentorId") == null) {
            response.getWriter().println("Mentor ID not found in session!");
            return;
        }
        int mentorId = (Integer) session.getAttribute("mentorId");

        String query = "SELECT s.student_id, s.name, s.email, " +
                       "s.department, s.year_of_study " +
                       "FROM students s " +
                       "JOIN mentor_assignments a " +
                       "ON s.student_id = a.student_id " +
                       "WHERE a.mentor_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, mentorId);

            ResultSet rs = ps.executeQuery();

            PrintWriter out = response.getWriter();

            out.println("<html><head>");
            out.println("<title>My Students</title>");
            out.println("<link rel='stylesheet' href='css/my-students.css?v=2'>");
            out.println("</head><body>");
            out.println("<div class='students-container'>");

            out.println("<h2>My Assigned Students</h2>");

            out.println("<table border='1' cellpadding='10'>");

            out.println("<tr>");
            out.println("<th>Student ID</th>");
            out.println("<th>Name</th>");
            out.println("<th>Email</th>");
            out.println("<th>Department</th>");
            out.println("<th>Year</th>");
            out.println("</tr>");

            boolean found = false;

            while (rs.next()) {

                found = true;

                out.println("<tr>");
                out.println("<td>" + rs.getInt("student_id") + "</td>");
                out.println("<td>" + rs.getString("name") + "</td>");
                out.println("<td>" + rs.getString("email") + "</td>");
                out.println("<td>" + rs.getString("department") + "</td>");
                out.println("<td>" + rs.getInt("year_of_study") + "</td>");
                out.println("</tr>");
            }

            out.println("</table>");

            if (!found) {
                out.println("<p>No students assigned yet.</p>");
            }

            out.println("<a class='back-link' href='mentor-dashboard.html'>Back to Dashboard</a>");
            out.println("</div>");
            out.println("</body></html>");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Unable to display students!");
        }
    }
}
