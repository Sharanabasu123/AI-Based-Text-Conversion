<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.smartconverter.model.ConversionRecord" %>
<%@ page import="java.util.List" %>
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
    <title>Dashboard - AI Based Content Transformer</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="css/style.css">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <style>
        :root {
            --scc-blue: #2563eb;
            --scc-blue-dark: #1749b5;
            --scc-sky: #38bdf8;
            --scc-ink: #132033;
            --scc-muted: #64748b;
            --scc-line: #d9e5f5;
            --scc-soft: #f5f9ff;
            --scc-shadow: 0 20px 48px rgba(29, 78, 216, 0.12);
        }

        * {
            box-sizing: border-box;
        }

        body {
            min-height: 100vh;
            margin: 0;
            color: var(--scc-ink);
            font-family: 'Inter', system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
            background:
                radial-gradient(circle at top left, rgba(56, 189, 248, 0.14), transparent 34rem),
                linear-gradient(180deg, #ffffff 0%, #f4f8ff 52%, #ffffff 100%);
        }

        .app-navbar {
            position: sticky;
            top: 0;
            z-index: 1000;
            background: rgba(255, 255, 255, 0.94);
            border-bottom: 1px solid rgba(217, 229, 245, 0.9);
            box-shadow: 0 10px 30px rgba(15, 23, 42, 0.05);
            backdrop-filter: blur(18px);
        }

        .brand-lockup {
            display: inline-flex;
            align-items: center;
            gap: 12px;
            color: var(--scc-blue-dark);
            font-weight: 800;
            letter-spacing: 0;
            text-decoration: none;
        }

        .logo-mark {
            width: 42px;
            height: 42px;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            border-radius: 14px;
            color: #fff;
            background: linear-gradient(135deg, var(--scc-blue), var(--scc-sky));
            box-shadow: 0 12px 28px rgba(37, 99, 235, 0.26);
            font-weight: 800;
        }

        .navbar-nav .nav-link {
            color: var(--scc-muted);
            font-weight: 700;
            padding: 10px 14px;
            border-radius: 999px;
            transition: color 0.2s ease, background 0.2s ease;
        }

        .navbar-nav .nav-link.active,
        .navbar-nav .nav-link:hover {
            color: var(--scc-blue);
            background: #eef6ff;
        }

        .profile-chip {
            width: 40px;
            height: 40px;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            border-radius: 50%;
            color: var(--scc-blue-dark);
            background: #eaf3ff;
            border: 1px solid #cfe2ff;
            font-weight: 800;
        }

        .btn-primary,
        .gradient-btn {
            border: 0;
            color: #fff;
            background: linear-gradient(135deg, var(--scc-blue), var(--scc-sky));
            box-shadow: 0 14px 30px rgba(37, 99, 235, 0.22);
        }

        .btn-primary:hover,
        .gradient-btn:hover {
            color: #fff;
            transform: translateY(-2px);
            box-shadow: 0 18px 38px rgba(37, 99, 235, 0.28);
        }

        .btn,
        button {
            transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease, background 0.2s ease;
        }

        .dashboard-shell {
            padding: 34px 0 56px;
        }

        .section-eyebrow,
        .eyebrow {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            margin-bottom: 10px;
            color: var(--scc-blue);
            font-size: 12px;
            font-weight: 800;
            letter-spacing: 0.08em;
            text-transform: uppercase;
        }

        .hero-section {
            position: relative;
            overflow: hidden;
            padding: 42px;
            border: 1px solid rgba(217, 229, 245, 0.9);
            border-radius: 30px;
            background:
                linear-gradient(135deg, rgba(255, 255, 255, 0.96), rgba(238, 246, 255, 0.92)),
                linear-gradient(135deg, rgba(37, 99, 235, 0.12), rgba(56, 189, 248, 0.12));
            box-shadow: var(--scc-shadow);
        }

        .hero-section::after {
            content: '';
            position: absolute;
            right: -160px;
            top: -170px;
            width: 420px;
            height: 420px;
            border-radius: 50%;
            background: radial-gradient(circle, rgba(37, 99, 235, 0.18), transparent 68%);
            pointer-events: none;
        }

        .hero-copy {
            position: relative;
            z-index: 1;
        }

        .hero-copy h1 {
            max-width: 720px;
            margin: 0;
            color: var(--scc-ink);
            font-size: clamp(2.2rem, 4vw, 4.5rem);
            font-weight: 800;
            line-height: 1.05;
        }

        .hero-copy p {
            max-width: 640px;
            margin: 18px 0 0;
            color: var(--scc-muted);
            font-size: 1.08rem;
            line-height: 1.8;
        }

        .hero-actions {
            display: flex;
            flex-wrap: wrap;
            gap: 14px;
            margin-top: 28px;
        }

        .hero-actions .btn {
            min-height: 48px;
            padding: 12px 20px;
            border-radius: 999px;
            font-weight: 800;
        }

        .feature-stack {
            position: relative;
            z-index: 1;
            display: grid;
            gap: 16px;
        }

        .hero-feature-card,
        .panel-card,
        .stat-card,
        .converter-card,
        .footer-card {
            border: 1px solid rgba(217, 229, 245, 0.92);
            border-radius: 24px;
            background: rgba(255, 255, 255, 0.86);
            box-shadow: var(--scc-shadow);
            backdrop-filter: blur(16px);
            transition: transform 0.22s ease, box-shadow 0.22s ease, border-color 0.22s ease;
        }

        .hero-feature-card:hover,
        .panel-card:hover,
        .stat-card:hover,
        .format-select-card:hover {
            transform: translateY(-5px);
            border-color: rgba(37, 99, 235, 0.35);
            box-shadow: 0 24px 56px rgba(29, 78, 216, 0.16);
        }

        .hero-feature-card {
            display: flex;
            align-items: center;
            gap: 16px;
            padding: 18px;
        }

        .feature-icon,
        .panel-icon,
        .stat-icon {
            width: 48px;
            height: 48px;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            flex: 0 0 auto;
            border-radius: 16px;
            color: #fff;
            background: linear-gradient(135deg, var(--scc-blue), var(--scc-sky));
            box-shadow: 0 12px 26px rgba(37, 99, 235, 0.24);
            font-size: 22px;
        }

        .hero-feature-card h3 {
            margin: 0 0 4px;
            font-size: 1rem;
            font-weight: 800;
        }

        .hero-feature-card p,
        .panel-card p {
            margin: 0;
            color: var(--scc-muted);
            line-height: 1.6;
        }

        .user-card {
            display: inline-flex;
            flex-direction: column;
            gap: 4px;
            padding: 14px 18px;
            border-radius: 18px;
            background: #f8fbff;
            border: 1px solid var(--scc-line);
        }

        .user-card span {
            color: var(--scc-muted);
            font-size: 0.8rem;
            font-weight: 700;
            text-transform: uppercase;
        }

        .user-card strong {
            color: var(--scc-ink);
            overflow-wrap: anywhere;
        }

        .converter-card {
            padding: 30px;
        }

        .converter-topline {
            display: flex;
            align-items: flex-start;
            justify-content: space-between;
            gap: 20px;
            margin-bottom: 24px;
        }

        .converter-heading h2,
        .content-entry-header h2,
        .section-title {
            margin: 0;
            color: var(--scc-ink);
            font-size: clamp(1.5rem, 2vw, 2.1rem);
            font-weight: 800;
        }

        .format-select-grid {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 18px;
        }

        .format-select-card {
            position: relative;
            min-height: 170px;
            padding: 22px;
            text-align: left;
            border: 1px solid var(--scc-line);
            border-radius: 24px;
            background: linear-gradient(180deg, #ffffff 0%, #f8fbff 100%);
            box-shadow: 0 14px 34px rgba(15, 23, 42, 0.07);
        }

        .format-select-card.active {
            border-color: rgba(37, 99, 235, 0.75);
            background: linear-gradient(180deg, #eef6ff 0%, #ffffff 100%);
        }

        .format-badge {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            margin-bottom: 16px;
            padding: 8px 12px;
            border-radius: 999px;
            color: var(--scc-blue-dark);
            background: #eaf3ff;
            font-size: 0.82rem;
            font-weight: 800;
        }

        .format-select-card strong {
            display: block;
            margin-bottom: 8px;
            color: var(--scc-ink);
            font-size: 1.12rem;
        }

        .format-select-card small {
            color: var(--scc-muted);
            line-height: 1.6;
        }

        .content-entry-panel {
            display: none;
            margin-top: 26px;
            padding: 24px;
            border: 1px solid var(--scc-line);
            border-radius: 24px;
            background: #f8fbff;
        }

        .content-entry-panel.is-open {
            display: block;
            animation: fadeSlideUp 0.32s ease both;
        }

        .content-entry-header {
            display: flex;
            align-items: flex-start;
            justify-content: space-between;
            gap: 18px;
            margin-bottom: 20px;
        }

        .form-label {
            color: var(--scc-ink);
            font-weight: 800;
        }

        .source-textarea {
            min-height: 260px;
            padding: 18px;
            border: 1px solid var(--scc-line);
            border-radius: 20px;
            background: #ffffff;
            box-shadow: inset 0 2px 8px rgba(15, 23, 42, 0.03);
            resize: vertical;
        }

        .source-textarea:focus {
            border-color: var(--scc-blue);
            box-shadow: 0 0 0 0.22rem rgba(37, 99, 235, 0.14);
        }

        .script-language-panel {
            display: none;
            margin-top: 18px;
            padding: 18px;
            border: 1px solid var(--scc-line);
            border-radius: 20px;
            background: #ffffff;
        }

        .script-language-panel.is-visible {
            display: block;
        }

        .language-choice-group {
            display: flex;
            flex-wrap: wrap;
            gap: 12px;
            margin-top: 10px;
        }

        .language-choice {
            min-width: 120px;
            padding: 11px 16px;
            border: 1px solid var(--scc-line);
            border-radius: 999px;
            color: var(--scc-muted);
            background: #f8fbff;
            font-weight: 800;
        }

        .language-choice.active,
        .language-choice:hover {
            color: #fff;
            border-color: transparent;
            background: linear-gradient(135deg, var(--scc-blue), var(--scc-sky));
        }

        .loader-container {
            display: none;
            margin-top: 18px;
            padding: 18px;
            text-align: center;
            border-radius: 18px;
            background: #ffffff;
            border: 1px solid var(--scc-line);
        }

        .loader {
            width: 34px;
            height: 34px;
            margin: 0 auto 10px;
            border: 4px solid #dbeafe;
            border-top-color: var(--scc-blue);
            border-radius: 50%;
            animation: spin 0.8s linear infinite;
        }

        .loader-container p {
            margin: 0;
            color: var(--scc-muted);
            font-weight: 700;
        }

        .conversion-actions {
            display: flex;
            justify-content: flex-end;
            margin-top: 22px;
        }

        .conversion-actions .btn {
            min-width: 180px;
            min-height: 52px;
            border-radius: 999px;
            font-weight: 800;
        }

        .analytics-grid {
            display: grid;
            grid-template-columns: 0.9fr 1.1fr;
            gap: 24px;
        }

        .panel-card {
            padding: 26px;
        }

        .panel-heading {
            display: flex;
            align-items: center;
            gap: 14px;
            margin-bottom: 18px;
        }

        .panel-heading h3 {
            margin: 0;
            font-size: 1.35rem;
            font-weight: 800;
        }

        .quick-actions-list {
            display: grid;
            gap: 12px;
        }

        .quick-action-link {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 12px;
            padding: 15px 16px;
            color: var(--scc-ink);
            text-decoration: none;
            border: 1px solid var(--scc-line);
            border-radius: 18px;
            background: #f8fbff;
            font-weight: 800;
            transition: transform 0.2s ease, border-color 0.2s ease, background 0.2s ease;
        }

        .quick-action-link:hover {
            color: var(--scc-blue-dark);
            border-color: rgba(37, 99, 235, 0.35);
            background: #eef6ff;
            transform: translateX(4px);
        }

        .stats-grid {
            display: grid;
            grid-template-columns: repeat(2, minmax(0, 1fr));
            gap: 16px;
        }

        .bottom-analytics-grid {
            display: grid;
            grid-template-columns: repeat(5, minmax(0, 1fr));
            gap: 16px;
        }

        .history-card {
            margin-top: 24px;
        }

        .history-table-wrap {
            overflow-x: auto;
        }

        .history-table {
            width: 100%;
            margin: 0;
            min-width: 680px;
        }

        .history-table th {
            color: var(--scc-muted);
            font-size: 0.78rem;
            letter-spacing: 0.04em;
            text-transform: uppercase;
        }

        .history-table td,
        .history-table th {
            padding: 14px 12px;
            border-bottom: 1px solid var(--scc-line);
            vertical-align: middle;
        }

        .history-type-pill {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            padding: 7px 10px;
            border-radius: 999px;
            color: var(--scc-blue-dark);
            background: #eaf3ff;
            font-size: 0.8rem;
            font-weight: 800;
            text-transform: uppercase;
        }

        .stat-card {
            padding: 22px;
        }

        .stat-card .stat-top {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 12px;
            margin-bottom: 18px;
        }

        .stat-number {
            margin: 0;
            color: var(--scc-ink);
            font-size: 2.15rem;
            font-weight: 800;
            line-height: 1;
        }

        .stat-label {
            margin: 8px 0 0;
            color: var(--scc-muted);
            font-weight: 700;
        }

        .site-footer {
            padding: 28px 0 34px;
            background: #ffffff;
            border-top: 1px solid var(--scc-line);
        }

        .footer-card {
            padding: 24px;
            background: linear-gradient(135deg, #ffffff, #f4f9ff);
        }

        .footer-brand {
            margin: 0 0 6px;
            color: var(--scc-blue-dark);
            font-weight: 800;
        }

        .footer-muted {
            margin: 0;
            color: var(--scc-muted);
        }

        .footer-links,
        .social-links {
            display: flex;
            flex-wrap: wrap;
            gap: 14px;
        }

        .footer-links a,
        .social-links a {
            color: var(--scc-muted);
            text-decoration: none;
            font-weight: 700;
        }

        .footer-links a:hover,
        .social-links a:hover {
            color: var(--scc-blue);
        }

        .social-links a {
            width: 38px;
            height: 38px;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            border-radius: 50%;
            background: #eef6ff;
            color: var(--scc-blue);
        }

        @keyframes fadeSlideUp {
            from {
                opacity: 0;
                transform: translateY(12px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }

        @keyframes spin {
            to {
                transform: rotate(360deg);
            }
        }

        @media (max-width: 991px) {
            .hero-section {
                padding: 30px;
            }

            .format-select-grid,
            .analytics-grid,
            .bottom-analytics-grid {
                grid-template-columns: 1fr;
            }

            .converter-topline,
            .content-entry-header {
                flex-direction: column;
            }

            .conversion-actions {
                justify-content: stretch;
            }

            .conversion-actions .btn {
                width: 100%;
            }
        }

        @media (max-width: 575px) {
            .dashboard-shell {
                padding-top: 20px;
            }

            .hero-section,
            .converter-card,
            .panel-card,
            .footer-card {
                border-radius: 20px;
                padding: 22px;
            }

            .stats-grid {
                grid-template-columns: 1fr;
            }

            .hero-actions .btn,
            .language-choice {
                width: 100%;
            }
        }
    </style>
</head>
<body>
    <nav class="navbar navbar-expand-lg app-navbar">
        <div class="container">
            <a class="navbar-brand brand-lockup" href="dashboard">
                <span class="logo-mark">CT</span>
                <span>AI Based Content Transformer</span>
            </a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNav" aria-controls="mainNav" aria-expanded="false" aria-label="Toggle navigation">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="mainNav">
                <div class="navbar-nav ms-auto align-items-lg-center gap-lg-2">
                    <a class="nav-link active" href="dashboard">Dashboard</a>
                    <a class="nav-link" href="index.jsp">Home</a>
                    <a class="nav-link" href="about.jsp">About</a>
                    <a class="nav-link" href="feedback.jsp">Feedback</a>
                    <span class="profile-chip" title="<%= userName %>"><%= (userName != null && !userName.trim().isEmpty()) ? userName.trim().substring(0, 1).toUpperCase() : "U" %></span>
                    <a class="btn btn-primary btn-sm px-3 rounded-pill" href="logout">Logout</a>
                </div>
            </div>
        </div>
    </nav>

    <main class="dashboard-shell">
        <div class="container">
            <section class="hero-section mb-4">
                <div class="row g-4 align-items-center">
                    <div class="col-lg-7 hero-copy">
                        <span class="section-eyebrow"><i class="bi bi-stars"></i> Dashboard</span>
                        <h1>Welcome back, <%= userName %>!</h1>
                        <p>Convert educational content into PDF notes, PPT slides, and  explanations instantly.</p>
                        <div class="hero-actions">
                            <a class="btn gradient-btn" href="#conversionSection"><i class="bi bi-lightning-charge-fill me-2"></i>Start Conversion</a>
                            <a class="btn btn-outline-primary" href="#analyticsSection"><i class="bi bi-clock-history me-2"></i>View History</a>
                        </div>
                    </div>
                    <div class="col-lg-5">
                        <div class="feature-stack">
                            <article class="hero-feature-card">
                                <span class="feature-icon"><i class="bi bi-file-earmark-pdf-fill"></i></span>
                                <div>
                                    <h3>PDF Notes</h3>
                                    <p>Generate structured study notes with clean sections.</p>
                                </div>
                            </article>
                            <article class="hero-feature-card">
                                <span class="feature-icon"><i class="bi bi-file-earmark-slides-fill"></i></span>
                                <div>
                                    <h3>PPT Slides</h3>
                                    <p>Create presentation-ready slides from raw content.</p>
                                </div>
                            </article>
                            <article class="hero-feature-card">
                                <span class="feature-icon"><i class="bi bi-camera-video-fill"></i></span>
                                <div>
                                    <h3> Explanation</h3>
                                    <p>Prepare narration text for simple  explanations.</p>
                                </div>
                            </article>
                        </div>
                    </div>
                </div>
            </section>

            <%
                String error = request.getParameter("error");
                if (error != null) {
            %>
                <div class="alert alert-danger rounded-4 shadow-sm"><%= error %></div>
            <%
                }
            %>

            <section class="converter-card mb-4" id="conversionSection">
                <div class="converter-topline">
                    <div class="converter-heading">
                        <span class="eyebrow"><i class="bi bi-magic"></i> Main conversion</span>
                        <h2>Create your next learning asset</h2>
                    </div>
                    <div class="user-card">
                        <span class="eyebrow" style="margin-bottom: 2px; font-size: 10px;">Logged in as</span>
                        <strong><%= userName %></strong>
                        <small style="color: var(--scc-muted); font-weight: 500;"><%= session.getAttribute("userEmail") != null ? session.getAttribute("userEmail") : "User" %></small>
                    </div>
                </div>

                <div class="format-select-grid">
                    <button type="button" class="format-select-card" data-open-converter="pdf">
                        <span class="format-badge"><i class="bi bi-file-earmark-pdf-fill"></i> PDF</span>
                        <strong>Convert to PDF</strong>
                        <small>Structured notes for reading and sharing.</small>
                    </button>
                    <button type="button" class="format-select-card" data-open-converter="ppt">
                        <span class="format-badge"><i class="bi bi-file-earmark-slides-fill"></i> PPT</span>
                        <strong>Convert to PPT</strong>
                        <small>Presentation-ready slide content.</small>
                    </button>
                    <button type="button" class="format-select-card" data-open-converter="script">
                        <span class="format-badge"><i class="bi bi-camera-video-fill"></i> Explanation</span>
                        <strong> Explanation</strong>
                        <small>Beginner-friendly educational narration content.</small>
                    </button>
                </div>

                <form id="convertForm" action="convert" method="POST" class="content-entry-panel">
                    <input type="hidden" id="convertType" name="convertType" value="">
                    <input type="hidden" id="scriptLanguage" name="scriptLanguage" value="english">
                    <div class="content-entry-header">
                        <div>
                            <span class="eyebrow"><i class="bi bi-pencil-square"></i> Source content</span>
                            <h2 id="selectedFormatTitle">Add your content</h2>
                        </div>
                        <button type="button" class="btn btn-outline-primary rounded-pill px-4" id="changeFormatBtn">Change format</button>
                    </div>

                    <label for="inputText" class="form-label">Your Text</label>
                    <textarea id="inputText" name="inputText" class="form-control source-textarea" placeholder="Paste notes, article content, lesson material, or a topic explanation here..." required></textarea>

                    <div id="scriptLanguagePanel" class="script-language-panel">
                        <span class="form-label"><i class="bi bi-translate me-2"></i>Video Explanation Language</span>
                        <div class="language-choice-group">
                            <button type="button" class="language-choice active" data-script-language="english">English</button>
                            <button type="button" class="language-choice" data-script-language="kannada">Kannada</button>
                        </div>
                    </div>

                    <div id="loaderContainer" class="loader-container">
                        <div class="loader"></div>
                        <p>Processing your content. Please wait.</p>
                    </div>

                    <div class="conversion-actions">
                        <button type="submit" id="selectedConvertBtn" class="btn btn-primary btn-lg">Convert</button>
                    </div>
                </form>
            </section>

            <section class="analytics-grid" id="analyticsSection">
                <article class="panel-card">
                    <div class="panel-heading">
                        <span class="panel-icon"><i class="bi bi-cursor-fill"></i></span>
                        <div>
                            <span class="eyebrow mb-1">Quick actions</span>
                            <h3>Move faster</h3>
                        </div>
                    </div>
                    <div class="quick-actions-list">
                        <a class="quick-action-link" href="#conversionSection" id="newConversionLink"><span><i class="bi bi-plus-circle me-2"></i>New Conversion</span><i class="bi bi-arrow-right"></i></a>
                        <a class="quick-action-link" href="#analyticsSection"><span><i class="bi bi-clock-history me-2"></i>Conversion History</span><i class="bi bi-arrow-right"></i></a>
                        <a class="quick-action-link" href="result.jsp"><span><i class="bi bi-download me-2"></i>Download Files</span><i class="bi bi-arrow-right"></i></a>
                        <a class="quick-action-link" href="feedback.jsp"><span><i class="bi bi-chat-left-text me-2"></i>Send Feedback</span><i class="bi bi-arrow-right"></i></a>
                    </div>
                </article>

                <article class="panel-card">
                    <div class="panel-heading">
                        <span class="panel-icon"><i class="bi bi-bar-chart-fill"></i></span>
                        <div>
                            <span class="eyebrow mb-1">Statistics</span>
                            <h3>Conversion overview</h3>
                        </div>
                    </div>
                    <div class="stats-grid">
                        <div class="stat-card" style="grid-column: span 2;">
                            <canvas id="conversionChart" style="max-height: 250px;"></canvas>
                        </div>
                        <%
                            Integer pdfCount = (Integer) session.getAttribute("pdfCount");
                            Integer pptCount = (Integer) session.getAttribute("pptCount");
                            Integer scriptCount = (Integer) session.getAttribute("scriptCount");
                            Integer totalDownloads = (Integer) session.getAttribute("totalDownloads");
                            Integer totalConversions = (Integer) session.getAttribute("totalConversions");
                            Integer thisMonthConversions = (Integer) session.getAttribute("thisMonthConversions");
                            
                            if (pdfCount == null) pdfCount = 0;
                            if (pptCount == null) pptCount = 0;
                            if (scriptCount == null) scriptCount = 0;
                            if (totalDownloads == null) totalDownloads = 0;
                            if (totalConversions == null) totalConversions = 0;
                            if (thisMonthConversions == null) thisMonthConversions = 0;
                        %>
                        <div class="stat-card">
                            <div class="stat-top">
                                <span class="stat-icon"><i class="bi bi-file-earmark-pdf-fill"></i></span>
                            </div>
                            <p class="stat-number" data-counter="<%= pdfCount %>"><%= pdfCount %></p>
                            <p class="stat-label">Total PDFs Generated</p>
                        </div>
                        <div class="stat-card">
                            <div class="stat-top">
                                <span class="stat-icon"><i class="bi bi-file-earmark-slides-fill"></i></span>
                            </div>
                            <p class="stat-number" data-counter="<%= pptCount %>"><%= pptCount %></p>
                            <p class="stat-label">Total PPTs Generated</p>
                        </div>
                        <div class="stat-card">
                            <div class="stat-top">
                                <span class="stat-icon"><i class="bi bi-camera-video-fill"></i></span>
                            </div>
                            <p class="stat-number" data-counter="<%= scriptCount %>"><%= scriptCount %></p>
                            <p class="stat-label">Video Explanations</p>
                        </div>
                        <div class="stat-card">
                            <div class="stat-top">
                                <span class="stat-icon"><i class="bi bi-cloud-arrow-down-fill"></i></span>
                            </div>
                            <p class="stat-number" data-counter="<%= totalDownloads %>"><%= totalDownloads %></p>
                            <p class="stat-label">Total Downloads</p>
                        </div>
                        <div class="stat-card">
                            <div class="stat-top">
                                <span class="stat-icon"><i class="bi bi-hourglass-split"></i></span>
                            </div>
                            <p class="stat-number" data-counter="<%= totalConversions %>"><%= totalConversions %></p>
                            <p class="stat-label">Total Conversions</p>
                        </div>
                        <div class="stat-card">
                            <div class="stat-top">
                                <span class="stat-icon"><i class="bi bi-calendar3"></i></span>
                            </div>
                            <p class="stat-number" data-counter="<%= thisMonthConversions %>"><%= thisMonthConversions %></p>
                            <p class="stat-label">This Month</p>
                        </div>
                    </div>
                </article>
            </section>

            <section class="panel-card history-card" aria-label="Dashboard analytics">
                <div class="panel-heading">
                    <span class="panel-icon"><i class="bi bi-graph-up-arrow"></i></span>
                    <div>
                        <span class="eyebrow mb-1">Analytics</span>
                        <h3>Activity summary</h3>
                    </div>
                </div>
                <div class="bottom-analytics-grid">
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-icon"><i class="bi bi-cloud-arrow-down-fill"></i></span></div>
                        <p class="stat-number" data-counter="<%= totalDownloads %>"><%= totalDownloads %></p>
                        <p class="stat-label">Downloaded Files Count</p>
                    </div>
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-icon"><i class="bi bi-clock-history"></i></span></div>
                        <p class="stat-number" data-counter="<%= totalConversions %>"><%= totalConversions %></p>
                        <p class="stat-label">Conversion History</p>
                    </div>
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-icon"><i class="bi bi-file-earmark-pdf-fill"></i></span></div>
                        <p class="stat-number" data-counter="<%= pdfCount %>"><%= pdfCount %></p>
                        <p class="stat-label">Generated PDFs Count</p>
                    </div>
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-icon"><i class="bi bi-file-earmark-slides-fill"></i></span></div>
                        <p class="stat-number" data-counter="<%= pptCount %>"><%= pptCount %></p>
                        <p class="stat-label">Generated PPTs Count</p>
                    </div>
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-icon"><i class="bi bi-camera-video-fill"></i></span></div>
                        <p class="stat-number" data-counter="<%= scriptCount %>"><%= scriptCount %></p>
                        <p class="stat-label">Generated Video Explanations Count</p>
                    </div>
                </div>
            </section>

            <section class="panel-card history-card" aria-label="Conversion history">
                <div class="panel-heading">
                    <span class="panel-icon"><i class="bi bi-folder2-open"></i></span>
                    <div>
                        <span class="eyebrow mb-1">History</span>
                        <h3>Conversion History</h3>
                    </div>
                </div>
                <div class="history-table-wrap">
                    <table class="history-table">
                        <thead>
                            <tr>
                                <th>File name</th>
                                <th>Type</th>
                                <th>Date</th>
                                <th class="text-end">Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <%
                                List<ConversionRecord> conversionHistory = (List<ConversionRecord>) request.getAttribute("conversionHistory");
                                if (conversionHistory == null || conversionHistory.isEmpty()) {
                            %>
                                <tr>
                                    <td colspan="4" class="text-center text-muted py-4">No conversions yet. Start a new conversion to build your history.</td>
                                </tr>
                            <%
                                } else {
                                    for (ConversionRecord record : conversionHistory) {
                                        String typeLabel = "script".equalsIgnoreCase(record.getConversionType()) ? "Video Explanation" : record.getConversionType().toUpperCase();
                            %>
                                <tr>
                                    <td><strong><%= record.getFileName() %></strong></td>
                                    <td><span class="history-type-pill"><%= typeLabel %></span></td>
                                    <td><%= record.getCreatedAt() %></td>
                                    <td class="text-end">
                                        <a class="btn btn-outline-primary btn-sm rounded-pill" href="download?id=<%= record.getId() %>"><i class="bi bi-download me-1"></i>Download</a>
                                    </td>
                                </tr>
                            <%
                                    }
                                }
                            %>
                        </tbody>
                    </table>
                </div>
            </section>
        </div>
    </main>

    <footer class="site-footer">
        <div class="container">
            <div class="footer-card">
                <div class="row g-4 align-items-center">
                    <div class="col-lg-4">
                        <p class="footer-brand">AI Based Content Transformer &copy; 2026</p>
                        <p class="footer-muted">Modern tools for educational content conversion.</p>
                    </div>
                    <div class="col-lg-4">
                        <div class="footer-links justify-content-lg-center">
                            <a href="dashboard">Dashboard</a>
                            <a href="index.jsp">Home</a>
                            <a href="about.jsp">About</a>
                            <a href="feedback.jsp">Feedback</a>
                        </div>
                    </div>
                    <div class="col-lg-4">
                        <div class="d-flex flex-column align-items-lg-end gap-2">
                            <a class="footer-muted text-decoration-none" href="mailto:support@smartconverter.local">support@smartconverter.local</a>
                            <div class="social-links">
                                <a href="#" aria-label="LinkedIn"><i class="bi bi-linkedin"></i></a>
                                <a href="#" aria-label="GitHub"><i class="bi bi-github"></i></a>
                                <a href="#" aria-label="Instagram"><i class="bi bi-instagram"></i></a>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </footer>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
    <script src="js/main.js"></script>
    <script>
        document.addEventListener('DOMContentLoaded', function () {
            // Conversion Distribution Chart
            const ctx = document.getElementById('conversionChart').getContext('2d');
            new Chart(ctx, {
                type: 'doughnut',
                data: {
                    labels: ['PDF Notes', 'PPT Slides', 'Video Scripts'],
                    datasets: [{
                        data: [<%= pdfCount %>, <%= pptCount %>, <%= scriptCount %>],
                        backgroundColor: ['#2563eb', '#38bdf8', '#132033'],
                        borderWidth: 0,
                        hoverOffset: 10
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: {
                            position: 'bottom',
                            labels: {
                                font: { weight: 'bold', family: 'Inter' },
                                padding: 20
                            }
                        },
                        title: {
                            display: true,
                            text: 'Conversion Distribution',
                            font: { size: 16, weight: 'bold', family: 'Inter' }
                        }
                    },
                    cutout: '70%'
                }
            });
        });
    </script>
</body>
</html>
