<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String userName = (String) session.getAttribute("userName");
    if (userName == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Feedback - AI Based Content Transformer</title>
    <link rel="stylesheet" href="css/style.css">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
</head>
<body>
    <nav class="navbar">
        <a href="dashboard" class="navbar-brand"><span class="logo-mark">CT</span> AI Based Content Transformer</a>
        <div class="navbar-links">
            <a href="dashboard">Dashboard</a>
            <a href="index.jsp">Home</a>
            <a href="about.jsp">About</a>
            <a href="feedback.jsp">Feedback</a>
            <a href="profile.jsp" class="profile-chip"><%= (userName != null && !userName.trim().isEmpty()) ? userName.trim().substring(0, 1).toUpperCase() : "U" %></a>
        </div>
    </nav>

    <main class="app-shell narrow">
        <section class="content-panel">
            <span class="eyebrow">Feedback</span>
            <h1>Share your feedback</h1>
            <p>Your comments help improve the converter experience, downloads, and generated outputs.</p>

            <%
                String error = request.getParameter("error");
                if (error != null) {
            %>
                <div class="alert alert-danger"><%= error %></div>
            <%
                }
                String success = request.getParameter("success");
                if (success != null) {
            %>
                <div class="alert alert-success"><%= success %></div>
            <%
                }
            %>

            <form class="stacked-form" action="feedback" method="POST">
                <label for="rating">Rating</label>
                <select id="rating" name="rating" required>
                    <option value="">Choose rating</option>
                    <option>Excellent</option>
                    <option>Good</option>
                    <option>Average</option>
                    <option>Needs improvement</option>
                </select>

                <label for="message">Message</label>
                <textarea id="message" name="message" placeholder="Write feedback..." required></textarea>

                <div class="form-actions">
                    <button type="button" class="btn btn-outline" onclick="history.back()">Back</button>
                    <button type="submit" class="btn">Submit Feedback</button>
                    <a href="profile.jsp" class="btn btn-secondary">Next</a>
                </div>
            </form>
        </section>
    </main>
</body>
</html>
