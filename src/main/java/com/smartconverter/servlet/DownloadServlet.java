package com.smartconverter.servlet;

import com.smartconverter.model.ProcessedContent;
import com.smartconverter.util.ContentBuilder;
import com.smartconverter.util.ConversionTracker;
import com.smartconverter.util.PDFGenerator;
import com.smartconverter.util.PPTGenerator;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

@WebServlet("/download")
public class DownloadServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userName") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        Integer userId = (Integer) session.getAttribute("userId");
        boolean preview = "true".equalsIgnoreCase(request.getParameter("preview"));
        String idParameter = request.getParameter("id");
        if (idParameter != null && userId != null) {
            serveStoredFile(request, response, userId, idParameter, preview);
            return;
        }

        String type = request.getParameter("type");
        ProcessedContent content = (ProcessedContent) session.getAttribute("processedContent");
        String sourceText = (String) session.getAttribute("sourceInputText");
        String userName = (String) session.getAttribute("userName");
        String generatedFileName = (String) session.getAttribute("generatedFileName");
        String generatedContentType = (String) session.getAttribute("generatedContentType");
        byte[] generatedFileBytes = (byte[]) session.getAttribute("generatedFileBytes");

        if (content == null && generatedFileBytes == null) {
            response.sendRedirect("dashboard?error=No content found to download.");
            return;
        }

        FilePayload payload = buildPayload(request, type, generatedFileName, generatedContentType, generatedFileBytes, sourceText, content, userName, session);
        if (payload == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid download type.");
            return;
        }

        writePayload(response, payload, preview);
        if (!preview && userId != null) {
            ConversionTracker.trackDownload(userId, payload.fileName);
        }
    }

    private void serveStoredFile(HttpServletRequest request, HttpServletResponse response, int userId, String idParameter, boolean preview) throws IOException {
        try {
            int conversionId = Integer.parseInt(idParameter);
            ConversionTracker.StoredFile storedFile = ConversionTracker.getStoredFile(userId, conversionId);
            if (storedFile == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Generated file was not found.");
                return;
            }
            FilePayload payload = new FilePayload(storedFile.getFileName(), storedFile.getContentType(), storedFile.getData());
            writePayload(response, payload, preview);
            if (!preview) {
                ConversionTracker.trackDownload(userId, storedFile.getFileName());
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid file id.");
        }
    }

    private FilePayload buildPayload(HttpServletRequest request, String type, String generatedFileName, String generatedContentType, byte[] generatedFileBytes,
                                     String sourceText, ProcessedContent content, String userName, HttpSession session) {
        String requestedType = type == null || type.trim().isEmpty() ? (String) session.getAttribute("requestedConvertType") : type;
        if (generatedFileBytes != null && matchesGeneratedType(requestedType, generatedFileName) && !isAlternateScriptLanguageRequest(request, requestedType, session)) {
            return new FilePayload(defaultName(generatedFileName, requestedType), generatedContentType, generatedFileBytes);
        }

        if ("pdf".equalsIgnoreCase(requestedType)) {
            return new FilePayload(defaultName(generatedFileName, "pdf"), "application/pdf", PDFGenerator.generatePDFNotes("Study Material", sourceText));
        }
        if ("ppt".equalsIgnoreCase(requestedType)) {
            return new FilePayload(defaultName(generatedFileName, "ppt"), "application/vnd.openxmlformats-officedocument.presentationml.presentation", PPTGenerator.generatePPT(content.getSlides(), userName));
        }
        if ("script".equalsIgnoreCase(requestedType) || "video".equalsIgnoreCase(requestedType)) {
            String language = requestLanguage(request, session);
            String explanation = ContentBuilder.buildVideoExplanation(sourceText, language);
            String fileName = "kannada".equalsIgnoreCase(language) ? "Video_Explanation_Kannada.txt" : "Video_Explanation_English.txt";
            return new FilePayload(fileName, "text/plain; charset=UTF-8", explanation.getBytes(StandardCharsets.UTF_8));
        }
        return null;
    }

    private String requestLanguage(HttpServletRequest request, HttpSession session) {
        String language = request.getParameter("language");
        if (language == null || language.trim().isEmpty()) {
            language = (String) session.getAttribute("scriptLanguage");
        }
        return language == null || language.trim().isEmpty() ? "english" : language;
    }

    private boolean matchesGeneratedType(String requestedType, String fileName) {
        if (requestedType == null || fileName == null) {
            return true;
        }
        String lower = fileName.toLowerCase();
        return ("pdf".equalsIgnoreCase(requestedType) && lower.endsWith(".pdf"))
                || ("ppt".equalsIgnoreCase(requestedType) && lower.endsWith(".pptx"))
                || (("script".equalsIgnoreCase(requestedType) || "video".equalsIgnoreCase(requestedType)) && lower.endsWith(".txt"));
    }

    private boolean isAlternateScriptLanguageRequest(HttpServletRequest request, String requestedType, HttpSession session) {
        if (!"script".equalsIgnoreCase(requestedType) && !"video".equalsIgnoreCase(requestedType)) {
            return false;
        }
        String requestedLanguage = request.getParameter("language");
        String sessionLanguage = (String) session.getAttribute("scriptLanguage");
        return requestedLanguage != null && sessionLanguage != null && !requestedLanguage.equalsIgnoreCase(sessionLanguage);
    }

    private String defaultName(String fileName, String type) {
        if (fileName != null && !fileName.trim().isEmpty()) {
            return fileName;
        }
        if ("ppt".equalsIgnoreCase(type)) {
            return "Smart_Presentation.pptx";
        }
        if ("script".equalsIgnoreCase(type) || "video".equalsIgnoreCase(type)) {
            return "Video_Explanation.txt";
        }
        return "Smart_Notes.pdf";
    }

    private void writePayload(HttpServletResponse response, FilePayload payload, boolean preview) throws IOException {
        response.setContentType(payload.contentType == null ? "application/octet-stream" : payload.contentType);
        response.setCharacterEncoding("UTF-8");
        String disposition = preview ? "inline" : "attachment";
        response.setHeader("Content-Disposition", disposition + "; filename=\"" + payload.fileName + "\"");
        response.setContentLength(payload.bytes.length);
        try (OutputStream out = response.getOutputStream()) {
            out.write(payload.bytes);
            out.flush();
        }
    }

    private static final class FilePayload {
        private final String fileName;
        private final String contentType;
        private final byte[] bytes;

        private FilePayload(String fileName, String contentType, byte[] bytes) {
            this.fileName = fileName;
            this.contentType = contentType;
            this.bytes = bytes == null ? new byte[0] : bytes;
        }
    }
}
