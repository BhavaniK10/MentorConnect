
package edu.jsp.mentorconnect;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/verifyProgress")
public class VerifyProgressServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        response.setContentType("text/plain;charset=UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null ||
            !"mentor".equals(session.getAttribute("role")) ||
            session.getAttribute("mentorId") == null) {

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().println("Please login as mentor.");
            return;
        }

        try {

            int mentorId = (Integer) session.getAttribute("mentorId");

            int markId = Integer.parseInt(
                    request.getParameter("markId"));

            if (markId <= 0) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("Invalid mark ID.");
                return;
            }

            String query =
                    "UPDATE student_marks sm " +
                    "JOIN mentor_assignments ma " +
                    "ON sm.student_id = ma.student_id " +
                    "SET sm.verification_status = 'Verified', " +
                    "sm.verified_by = ?, " +
                    "sm.verified_at = NOW() " +
                    "WHERE sm.mark_id = ? " +
                    "AND ma.mentor_id = ? " +
                    "AND sm.verification_status = 'Pending'";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, mentorId);
                ps.setInt(2, markId);
                ps.setInt(3, mentorId);

                int result = ps.executeUpdate();

                if (result > 0) {

                    response.getWriter().println(
                            "Marks verified successfully!");

                } else {

                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);

                    response.getWriter().println(
                            "No pending marks found for your assigned student.");
                }
            }

        } catch (NumberFormatException e) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Invalid mark ID.");

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            response.getWriter().println(
                    "Unable to verify marks.");
        }
    }
}
