package com.smartconverter.servlet;

import com.smartconverter.util.DBConnection;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebServlet("/feedback")
public class FeedbackServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String rating = request.getParameter("rating");
        String message = request.getParameter("message");
        if (isBlank(rating) || isBlank(message)) {
            response.sendRedirect("feedback.jsp?error=Please enter rating and feedback message.");
            return;
        }

        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                response.sendRedirect("feedback.jsp?error=Database connection failed. Please check MySQL.");
                return;
            }

            String sql = "INSERT INTO feedback (user_id, rating, message) VALUES (?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, (Integer) session.getAttribute("userId"));
                statement.setString(2, rating.trim());
                statement.setString(3, message.trim());
                statement.executeUpdate();
            }
            response.sendRedirect("feedback.jsp?success=Feedback saved successfully.");
        } catch (SQLException e) {
            response.sendRedirect("feedback.jsp?error=Could not save feedback. Please try again.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
