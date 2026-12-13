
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

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String role = request.getParameter("role");

        String table = "";

        if ("admin".equals(role)) {
            table = "admins";
        }
        else if ("mentor".equals(role)) {
            table = "mentors";
        }
        else if ("student".equals(role)) {
            table = "students";
        }
        else {
            response.getWriter().println("Invalid Role!");
            return;
        }

        String query = "SELECT * FROM " + table +
                       " WHERE email = ? AND password = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                HttpSession session = request.getSession(true);

                session.setAttribute("role", role);

                if ("admin".equals(role)) {

                    session.setMaxInactiveInterval(30 * 60);
                    response.sendRedirect("admin-dashboard.html");
                }
                else if ("mentor".equals(role)) {

                    int mentorId = rs.getInt("mentor_id");
                    String mentorName = rs.getString("name");

                    session.setAttribute("mentorId", mentorId);
                    session.setAttribute("mentorName", mentorName);

                    session.setMaxInactiveInterval(30 * 60);

                    response.sendRedirect("mentor-dashboard.html");
                }
                else if ("student".equals(role)) {

                    int studentId = rs.getInt("student_id");
                    String studentName = rs.getString("name");

                    session.setAttribute("studentId", studentId);
                    session.setAttribute("studentName", studentName);

                    session.setMaxInactiveInterval(30 * 60);

                    response.sendRedirect("student-dashboard.html");
                }
            }
            else {
                response.getWriter().println("Invalid Email or Password!");
            }

        }
        catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Something went wrong!");
        }
    }
}
