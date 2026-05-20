package com.smartconverter.servlet;

import com.smartconverter.util.DBConnection;
import com.smartconverter.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (isBlank(email) || isBlank(password)) {
            response.sendRedirect("login.jsp?error=Please enter your email and password.");
            return;
        }

        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                response.sendRedirect("login.jsp?error=Database connection failed. Please check MySQL.");
                return;
            }

            String sql = "SELECT id, username, email, password FROM users WHERE email = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, email.trim().toLowerCase());
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next() || !PasswordUtil.matches(password, resultSet.getString("password"))) {
                        response.sendRedirect("login.jsp?error=Invalid email or password. Register first if you do not have an account.");
                        return;
                    }

                    HttpSession session = request.getSession();
                    session.setAttribute("userId", resultSet.getInt("id"));
                    session.setAttribute("userName", resultSet.getString("username"));
                    session.setAttribute("userEmail", resultSet.getString("email"));
                    response.sendRedirect("dashboard");
                }
            }
        } catch (SQLException e) {
            response.sendRedirect("login.jsp?error=Login failed. Please try again.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
