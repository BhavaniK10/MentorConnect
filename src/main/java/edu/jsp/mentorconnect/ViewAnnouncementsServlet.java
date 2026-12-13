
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

@WebServlet("/viewAnnouncements")
public class ViewAnnouncementsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("role") == null) {
            response.sendRedirect("index.html");
            return;
        }

        String role = (String) session.getAttribute("role");

        String dashboard = "";

        if ("admin".equals(role)) {
            dashboard = "admin-dashboard.html";
        }
        else if ("mentor".equals(role)) {
            dashboard = "mentor-dashboard.html";
        }
        else if ("student".equals(role)) {
            dashboard = "student-dashboard.html";
        }
        else {
            response.sendRedirect("index.html");
            return;
        }

        String query = "SELECT * FROM announcements ORDER BY created_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            java.io.PrintWriter out = response.getWriter();

            out.println("<html><head><title>Announcements</title></head><body>");
            out.println("<h2>Announcements</h2>");

            boolean found = false;

            while (rs.next()) {
                found = true;

                out.println("<div style='border:1px solid #ccc; padding:15px; margin:15px;'>");
                out.println("<h3>" + rs.getString("title") + "</h3>");
                out.println("<p>" + rs.getString("message") + "</p>");
                out.println("<small>" + rs.getTimestamp("created_at") + "</small>");
                out.println("</div>");
            }

            if (!found) {
                out.println("<p>No announcements available.</p>");
            }

            out.println("<br><a href='" + dashboard + "'>Back to Dashboard</a>");
            out.println("</body></html>");

        }
        catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Unable to view announcements!");
        }
    }
}
