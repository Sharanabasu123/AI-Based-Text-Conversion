<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.smartconverter.model.ProcessedContent" %>
<%@ page import="com.smartconverter.model.Slide" %>
<%@ page import="java.util.List" %>
<%
    String userName = (String) session.getAttribute("userName");
    if (userName == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    ProcessedContent content = (ProcessedContent) session.getAttribute("processedContent");
    String requestedConvertType = (String) session.getAttribute("requestedConvertType");
    String scriptLanguage = (String) session.getAttribute("scriptLanguage");
    Integer generatedConversionId = (Integer) session.getAttribute("generatedConversionId");
    String sourceInputText = (String) session.getAttribute("sourceInputText");

    if (requestedConvertType == null || requestedConvertType.trim().isEmpty()) {
        requestedConvertType = "pdf";
    }
    if (scriptLanguage == null || scriptLanguage.trim().isEmpty()) {
        scriptLanguage = "english";
    }
    if (content == null) {
        response.sendRedirect("dashboard?error=No results to display. Please convert some text first.");
        return;
    }

    String typeLabel = "pdf".equalsIgnoreCase(requestedConvertType) ? "PDF"
            : "ppt".equalsIgnoreCase(requestedConvertType) ? "PPT"
            : "Video Explanation";
    String downloadUrl = generatedConversionId != null && generatedConversionId > 0
            ? "download?id=" + generatedConversionId
            : "download?type=" + requestedConvertType + ("script".equalsIgnoreCase(requestedConvertType) ? "&language=" + scriptLanguage : "");
    String previewUrl = generatedConversionId != null && generatedConversionId > 0
            ? "download?id=" + generatedConversionId + "&preview=true"
            : "download?type=" + requestedConvertType + "&preview=true";
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Results - AI Based Content Transformer</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="css/style.css">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
</head>
<body>
    <nav class="navbar navbar-expand-lg app-navbar">
        <div class="container">
            <a class="navbar-brand brand-lockup" href="dashboard">
                <span class="logo-mark">CT</span>
                <span>AI Based Content Transformer</span>
            </a>
            <div class="navbar-nav ms-auto align-items-lg-center gap-lg-2">
                <a class="nav-link" href="dashboard">Dashboard</a>
                <a class="nav-link" href="index.jsp">Home</a>
                <a class="nav-link" href="about.jsp">About</a>
                <a class="nav-link" href="feedback.jsp">Feedback</a>
                <a href="profile.jsp" class="profile-chip"><%= (userName != null && !userName.trim().isEmpty()) ? userName.trim().substring(0, 1).toUpperCase() : "U" %></a>
            </div>
        </div>
    </nav>

    <main class="app-shell">
        <section class="page-hero">
            <div>
                <span class="eyebrow">Results</span>
                <h1><%= typeLabel %> conversion completed</h1>
                <p>Your output is ready. Preview it first, then download the generated file.</p>
            </div>
            <div class="hero-actions">
                <a href="dashboard#conversionSection" class="btn btn-outline-primary">Convert Again</a>
                <a href="dashboard" class="btn btn-primary">Dashboard</a>
            </div>
        </section>

        <section class="download-grid">
            <article class="download-card">
                <span class="download-icon"><%= "script".equalsIgnoreCase(requestedConvertType) ? "TXT" : typeLabel %></span>
                <h3><%= typeLabel %> File</h3>
                <p>
                    <% if ("pdf".equalsIgnoreCase(requestedConvertType)) { %>
                        Full original content preserved in a professional study-material PDF.
                    <% } else if ("ppt".equalsIgnoreCase(requestedConvertType)) { %>
                        Professional colorful PPT structured from your original content.
                    <% } else { %>
                        Beginner-friendly educational explanation in <%= "kannada".equalsIgnoreCase(scriptLanguage) ? "Kannada" : "English" %>.
                    <% } %>
                </p>
                <div class="d-flex flex-wrap gap-2">
                    <button type="button" class="btn btn-outline-primary" data-bs-toggle="modal" data-bs-target="#previewModal">
                        <i class="bi bi-eye me-1"></i>Preview
                    </button>
                    <a href="<%= downloadUrl %>" class="btn btn-primary"><i class="bi bi-download me-1"></i>Download</a>
                </div>
                <% if ("script".equalsIgnoreCase(requestedConvertType)) { %>
                    <div class="script-download-links">
                        <a href="download?type=script&language=english">English</a>
                        <a href="download?type=script&language=kannada">Kannada</a>
                    </div>
                <% } %>
            </article>
        </section>

        <section class="panel-grid">
            <article class="content-panel">
                <h2>Your Text Preview</h2>
                <div class="content-box"><%= sourceInputText == null ? content.getNotes() : sourceInputText %></div>
            </article>
            <article class="content-panel">
                <h2>Video Explanation Preview</h2>
                <div class="content-box"><%= content.getScript() %></div>
            </article>
        </section>
    </main>

    <div class="modal fade" id="previewModal" tabindex="-1" aria-labelledby="previewModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-xl modal-dialog-scrollable">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="previewModalLabel"><%= typeLabel %> Preview</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <% if ("pdf".equalsIgnoreCase(requestedConvertType)) { %>
                        <iframe src="<%= previewUrl %>" title="PDF preview" style="width:100%; min-height:70vh; border:1px solid #dbeafe; border-radius:8px;"></iframe>
                    <% } else if ("ppt".equalsIgnoreCase(requestedConvertType)) { %>
                        <div class="row g-3">
                            <%
                                List<Slide> slides = content.getSlides();
                                if (slides != null) {
                                    int slideNumber = 1;
                                    for (Slide slide : slides) {
                            %>
                                <div class="col-md-6">
                                    <div class="download-card h-100">
                                        <span class="eyebrow">Slide <%= slideNumber++ %></span>
                                        <h3><%= slide.getTitle() %></h3>
                                        <ul class="mb-0">
                                            <%
                                                if (slide.getBulletPoints() != null) {
                                                    for (String bullet : slide.getBulletPoints()) {
                                            %>
                                                <li><%= bullet %></li>
                                            <%
                                                    }
                                                }
                                            %>
                                        </ul>
                                    </div>
                                </div>
                            <%
                                    }
                                }
                            %>
                        </div>
                    <% } else { %>
                        <div class="content-box" style="max-height:none;"><%= content.getScript() %></div>
                    <% } %>
                </div>
                <div class="modal-footer">
                    <a href="<%= downloadUrl %>" class="btn btn-primary"><i class="bi bi-download me-1"></i>Download</a>
                    <button type="button" class="btn btn-outline-primary" data-bs-dismiss="modal">Close</button>
                </div>
            </div>
        </div>
    </div>

    <footer class="site-footer text-center">&copy; 2026 AI Based Content Transformer. All rights reserved.</footer>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
