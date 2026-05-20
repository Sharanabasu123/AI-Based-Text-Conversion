package com.smartconverter.servlet;

import com.smartconverter.util.ConversionTracker;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userName") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId != null) {
            Map<String, Integer> stats = ConversionTracker.getUserStats(userId);
            session.setAttribute("pdfCount", stats.get("pdfCount"));
            session.setAttribute("pptCount", stats.get("pptCount"));
            session.setAttribute("scriptCount", stats.get("scriptCount"));
            session.setAttribute("totalDownloads", stats.get("totalDownloads"));
            session.setAttribute("totalConversions", stats.get("totalConversions"));
            session.setAttribute("thisMonthConversions", stats.get("thisMonthConversions"));
            request.setAttribute("conversionHistory", ConversionTracker.getRecentConversions(userId, 10));
        }

        request.getRequestDispatcher("dashboard.jsp").forward(request, response);
    }
}
