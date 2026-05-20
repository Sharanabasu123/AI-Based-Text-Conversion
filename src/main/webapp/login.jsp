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
    <title>Login - AI Based Content Transformer</title>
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
            <span class="eyebrow">Secure access</span>
            <h1>Login to your dashboard</h1>
            <p>Enter your details to open the conversion workspace.</p>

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

            <form action="login" method="POST" class="stacked-form">
                <div>
                    <label for="email" class="form-label">Email address</label>
                    <input type="email" id="email" name="email" class="form-control" placeholder="name@example.com" required>
                </div>
                <div>
                    <label for="password" class="form-label">Password</label>
                    <input type="password" id="password" name="password" class="form-control" placeholder="Enter your password" required>
                </div>
                <button type="submit" class="btn btn-primary btn-lg w-100">Login</button>
            </form>

            <p class="auth-switch">New user? <a href="register.jsp">Create an account</a></p>
        </section>
        <section class="auth-aside">
            <div class="metric-tile">
                <strong>PDF</strong>
                <span>Structured notes</span>
            </div>
            <div class="metric-tile">
                <strong>PPT</strong>
                <span>Presentation slides</span>
            </div>
            <div class="metric-tile">
                <strong>Script</strong>
                <span>Video narration</span>
            </div>
        </section>
    </main>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
