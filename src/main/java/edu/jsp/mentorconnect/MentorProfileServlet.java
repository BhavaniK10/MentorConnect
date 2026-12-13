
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

@WebServlet("/mentorProfile")
public class MentorProfileServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("mentorId") == null) {
            response.sendRedirect("index.html");
            return;
        }

        int mentorId = (Integer) session.getAttribute("mentorId");

        String query = "SELECT name, email, department FROM mentors WHERE mentor_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, mentorId);

            ResultSet rs = ps.executeQuery();

            PrintWriter out = response.getWriter();

            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>My Profile</title>");
            out.println("<link rel='stylesheet' href='css/mentor-my-profile.css'>");
            out.println("</head>");

            out.println("<body>");

            out.println("<div class='profile-container'>");

            out.println("<h2>My Profile</h2>");

            if (rs.next()) {

                out.println("<div class='profile-details'>");

                out.println("<p><b>Name:</b> " + rs.getString("name") + "</p>");
                out.println("<p><b>Email:</b> " + rs.getString("email") + "</p>");
                out.println("<p><b>Department:</b> " + rs.getString("department") + "</p>");

                out.println("</div>");

            } else {
                out.println("<div class='profile-details'>");
                out.println("<p>Profile not found!</p>");
                out.println("</div>");
            }

            out.println("<a class='back-button' href='mentor-dashboard.html'>Back to Dashboard</a>");

            out.println("</div>");

            out.println("</body>");
            out.println("</html>");

        } catch (Exception e) {

            e.printStackTrace();

            response.getWriter().println("Unable to display profile!");

        }
    }
}
