
package edu.jsp.mentorconnect;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/registerMentor")
public class RegisterMentorServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String department = request.getParameter("department");

        String query = "INSERT INTO mentors (name, email, password, department) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, department);

            int result = ps.executeUpdate();

            if (result > 0) {
                response.setContentType("text/html");
                response.getWriter().println("<html>");
                response.getWriter().println("<body>");
                response.getWriter().println("<h2>Mentor Registered Successfully!</h2>");
                response.getWriter().println("</body>");
                response.getWriter().println("</html>");
            }
            else {
                response.getWriter().println("Mentor registration failed!");
            }

        }
        catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Unable to register mentor. Email may already exist!");
        }
    }
}
