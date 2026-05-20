<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String userName = (String) session.getAttribute("userName");
    if (userName == null) {
        response.sendRedirect("index.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>About - AI Based Content Transformer</title>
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

    <main class="app-shell">
        <section class="page-hero">
            <div>
                <span class="eyebrow">About</span>
                <h1>Professional content conversion for learning and presenting</h1>
                <p>This Java servlet project turns raw text into useful output formats: structured notes, designed slides, and explanations.</p>
            </div>
        </section>

        <section class="panel-grid">
            <article class="content-panel">
                <h2>Features</h2>
                <ul class="feature-list">
                    <li>Automatic text summarization</li>
                    <li>Colorful slide-wise PPT generation</li>
                    <li>Structured PDF note generation</li>
                    <li>Video explanation generation</li>
                    <li>Dashboard, profile, and feedback pages</li>
                </ul>
            </article>
            <article class="content-panel">
                <h2>Technology</h2>
                <ul class="feature-list">
                    <li>Frontend: HTML, CSS, JavaScript, JSP</li>
                    <li>Backend: Java Servlets</li>
                    <li>Documents: OpenPDF and Apache POI</li>
                    <li>Server: Apache Tomcat</li>
                </ul>
            </article>
        </section>

        <div class="form-actions">
            <button type="button" class="btn btn-outline" onclick="history.back()">Back</button>
            <a href="<%= userName == null ? "login.jsp" : "feedback.jsp" %>" class="btn">Next</a>
        </div>
    </main>

    <footer>&copy; 2026 AI Based Content Transformer. All rights reserved.</footer>
</body>
</html>
