
package edu.jsp.mentorconnect;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/addAnnouncement")
public class AddAnnouncementServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        String title = request.getParameter("title");
        String message = request.getParameter("message");

        String query = "INSERT INTO announcements (title, message) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, title);
            ps.setString(2, message);

            int result = ps.executeUpdate();

            if (result > 0) {
                response.sendRedirect("add-announcement.html?success");
            } else {
                response.getWriter().println("Unable to add announcement!");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Something went wrong!");
        }
    }
}
