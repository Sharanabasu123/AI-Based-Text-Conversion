<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    if (session.getAttribute("userName") != null) {
        response.sendRedirect("dashboard");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register - AI Based Content Transformer</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="css/style.css">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
</head>
<body class="auth-page">
    <main class="auth-shell">
        <section class="auth-panel">
            <a href="index.jsp" class="brand-lockup mb-4">
                <span class="logo-mark">CT</span>
                <span>AI Based Content Transformer</span>
            </a>
            <span class="eyebrow">Create account</span>
            <h1>Register for Content Transformer</h1>
            <p>Create your account first. After registration, login with your email and password to open the dashboard.</p>

            <%
                String error = request.getParameter("error");
                if (error != null) {
            %>
                <div class="alert alert-danger"><%= error %></div>
            <%
                }
            %>

            <form action="register" method="POST" class="stacked-form">
                <div>
                    <label for="fullName" class="form-label">Full name</label>
                    <input type="text" id="fullName" name="fullName" class="form-control" placeholder="Enter your name" required>
                </div>
                <div>
                    <label for="email" class="form-label">Email address</label>
                    <input type="email" id="email" name="email" class="form-control" placeholder="name@example.com" required>
                </div>
                <div>
                    <label for="password" class="form-label">Password</label>
                    <input type="password" id="password" name="password" class="form-control" placeholder="Create a password" minlength="4" required>
                </div>
                <button type="submit" class="btn btn-primary btn-lg w-100">Register</button>
            </form>

            <p class="auth-switch">Already registered? <a href="login.jsp">Login</a></p>
        </section>
        <section class="auth-aside">
            <div class="metric-tile">
                <strong>Fast</strong>
                <span>One dashboard for all outputs</span>
            </div>
            <div class="metric-tile">
                <strong>Clean</strong>
                <span>Blue and white responsive UI</span>
            </div>
            <div class="metric-tile">
                <strong>Ready</strong>
                <span>PDF, PPT, and  explanation tools</span>
            </div>
        </section>
    </main>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
