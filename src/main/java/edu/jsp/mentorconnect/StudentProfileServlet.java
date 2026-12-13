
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

@WebServlet("/studentProfile")

public class StudentProfileServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("index.html");
            return;
        }

        int studentId = (Integer) session.getAttribute("studentId");

        String query = "SELECT name, email, department, year_of_study FROM students WHERE student_id = ?";

        response.setContentType("text/html;charset=UTF-8");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, studentId);

            ResultSet rs = ps.executeQuery();

            java.io.PrintWriter out = response.getWriter();

            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>My Profile</title>");
            out.println("<link rel='stylesheet' href='css/student-my-profile.css'>");
            out.println("</head>");

            out.println("<body>");

            out.println("<div class='profile-container'>");

            out.println("<h2>My Profile</h2>");

            if (rs.next()) {

                out.println("<div class='profile-details'>");

                out.println("<p><b>Name:</b> " + rs.getString("name") + "</p>");

                out.println("<p><b>Email:</b> " + rs.getString("email") + "</p>");

                out.println("<p><b>Department:</b> " + rs.getString("department") + "</p>");

                out.println("<p><b>Year of Study:</b> " + rs.getInt("year_of_study") + "</p>");

                out.println("</div>");

            }

            out.println("<a class='back-button' href='student-dashboard.html'>Back to Dashboard</a>");

            out.println("</div>");

            out.println("</body>");
            out.println("</html>");

        } catch (Exception e) {

            e.printStackTrace();

            response.getWriter().println("Unable to view student profile!");

        }

    }

}
