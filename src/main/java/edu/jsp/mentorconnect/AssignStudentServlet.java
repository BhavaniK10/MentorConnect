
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

@WebServlet("/assignStudent")
public class AssignStudentServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        try (Connection con = DBConnection.getConnection();
             PrintWriter out = response.getWriter()) {

            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>Assign Students - Mentor Connect</title>");

            out.println("<style>");

            out.println("* { box-sizing: border-box; }");

            out.println("body {");
            out.println("margin: 0;");
            out.println("padding: 20px;");
            out.println("font-family: Arial, sans-serif;");
            out.println("background: #F3F8F6;");
            out.println("min-height: 100vh;");
            out.println("display: flex;");
            out.println("justify-content: center;");
            out.println("align-items: center;");
            out.println("}");

            out.println(".container {");
            out.println("background: #FFFFFF;");
            out.println("width: 400px;");
            out.println("max-width: 100%;");
            out.println("padding: 35px;");
            out.println("border-radius: 10px;");
            out.println("box-shadow: 0 4px 15px rgba(21, 94, 99, 0.10);");
            out.println("}");

            out.println("h2 {");
            out.println("text-align: center;");
            out.println("color: #155E63;");
            out.println("margin-top: 0;");
            out.println("margin-bottom: 30px;");
            out.println("}");

            out.println("label {");
            out.println("display: block;");
            out.println("color: #234B4E;");
            out.println("font-weight: bold;");
            out.println("margin-bottom: 8px;");
            out.println("}");

            out.println("select {");
            out.println("width: 100%;");
            out.println("padding: 11px;");
            out.println("border: 1px solid #C9DAD7;");
            out.println("border-radius: 5px;");
            out.println("font-size: 15px;");
            out.println("margin-bottom: 22px;");
            out.println("background: #FFFFFF;");
            out.println("color: #334B4D;");
            out.println("outline: none;");
            out.println("}");

            out.println("select:focus {");
            out.println("border-color: #69AAA0;");
            out.println("box-shadow: 0 0 4px rgba(105, 170, 160, 0.3);");
            out.println("}");

            out.println("button {");
            out.println("width: 100%;");
            out.println("padding: 12px;");
            out.println("background: #155E63;");
            out.println("color: #FFFFFF;");
            out.println("border: none;");
            out.println("border-radius: 5px;");
            out.println("font-size: 15px;");
            out.println("cursor: pointer;");
            out.println("}");

            out.println("button:hover {");
            out.println("background: #104B4F;");
            out.println("}");

            out.println("</style>");
            out.println("</head>");

            out.println("<body>");
            out.println("<div class='container'>");

            out.println("<h2>Assign Student to Mentor</h2>");

            out.println("<form action='assignStudent' method='post'>");

            out.println("<label>Select Student:</label>");
            out.println("<select name='studentId' required>");
            out.println("<option value=''>Choose Student</option>");

            String studentQuery = "SELECT student_id, name FROM students";

            try (PreparedStatement ps = con.prepareStatement(studentQuery);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    out.println("<option value='" + rs.getInt("student_id") + "'>"
                            + rs.getString("name") + "</option>");
                }
            }

            out.println("</select>");

            out.println("<label>Select Mentor:</label>");
            out.println("<select name='mentorId' required>");
            out.println("<option value=''>Choose Mentor</option>");

            String mentorQuery = "SELECT mentor_id, name FROM mentors";

            try (PreparedStatement ps = con.prepareStatement(mentorQuery);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    out.println("<option value='" + rs.getInt("mentor_id") + "'>"
                            + rs.getString("name") + "</option>");
                }
            }

            out.println("</select>");

            out.println("<button type='submit'>Assign Student</button>");

            out.println("</form>");
            out.println("</div>");
            out.println("</body>");
            out.println("</html>");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Unable to load students and mentors!");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        int studentId = Integer.parseInt(request.getParameter("studentId"));
        int mentorId = Integer.parseInt(request.getParameter("mentorId"));

        String query = "INSERT INTO mentor_assignments (student_id, mentor_id) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, studentId);
            ps.setInt(2, mentorId);

            int result = ps.executeUpdate();

            response.setContentType("text/html;charset=UTF-8");

            if (result > 0) {
                response.getWriter().println("Student Assigned Successfully!");
            } else {
                response.getWriter().println("Student Assignment Failed!");
            }

        } catch (Exception e) {
            e.printStackTrace();

            if (e.getMessage().contains("Duplicate entry")) {
                response.getWriter().println(
                    "This student is already assigned to a mentor!"
                );
            } else {
                response.getWriter().println(
                    "Unable to assign student!"
                );
            }
        }
    }
}
