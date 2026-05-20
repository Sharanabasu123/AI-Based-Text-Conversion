package com.smartconverter.servlet;

import com.smartconverter.util.DBConnection;
import com.smartconverter.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (isBlank(fullName) || isBlank(email) || isBlank(password)) {
            response.sendRedirect("register.jsp?error=Please complete all fields.");
            return;
        }

        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                response.sendRedirect("register.jsp?error=Database connection failed. Please check MySQL.");
                return;
            }

            String sql = "INSERT INTO users (username, email, password) VALUES (?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, fullName.trim());
                statement.setString(2, email.trim().toLowerCase());
                statement.setString(3, PasswordUtil.hash(password.trim()));
                statement.executeUpdate();
            }

            response.sendRedirect("login.jsp?success=Registration successful. Please login with your email and password.");
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().toLowerCase().contains("duplicate")) {
                response.sendRedirect("register.jsp?error=This email is already registered. Please login.");
                return;
            }
            response.sendRedirect("register.jsp?error=Registration failed. Please try again.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
