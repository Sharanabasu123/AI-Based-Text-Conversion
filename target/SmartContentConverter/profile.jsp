<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String userName = (String) session.getAttribute("userName");
    String userEmail = (String) session.getAttribute("userEmail");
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
    <title>Profile - AI Based Content Transformer</title>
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
            <a href="logout" class="nav-button">Logout</a>
        </div>
    </nav>

    <main class="app-shell narrow">
        <section class="profile-card">
            <div class="profile-avatar"><%= (userName != null && !userName.trim().isEmpty()) ? userName.trim().substring(0, 1).toUpperCase() : "U" %></div>
            <div>
                <span class="eyebrow">Profile</span>
                <h1><%= userName %></h1>
                <p><%= userEmail %></p>
            </div>
        </section>

        <section class="content-panel">
            <h2>Account Overview</h2>
            <div class="detail-grid">
                <div><span>Name</span><strong><%= userName %></strong></div>
                <div><span>Email</span><strong><%= userEmail %></strong></div>
                <div><span>Plan</span><strong>Student Workspace</strong></div>
                <div><span>Status</span><strong>Active</strong></div>
            </div>
            <div class="form-actions">
                <button type="button" class="btn btn-outline" onclick="history.back()">Back</button>
                <a href="dashboard" class="btn">Dashboard</a>
                <a href="index.jsp" class="btn btn-secondary">Next</a>
            </div>
        </section>
    </main>
</body>
</html>
