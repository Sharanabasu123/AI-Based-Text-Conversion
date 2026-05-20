package com.smartconverter.servlet;

import com.google.gson.Gson;
import com.smartconverter.model.ProcessedContent;
import com.smartconverter.util.ContentBuilder;
import com.smartconverter.util.DBConnection;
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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;

@WebServlet("/convert")
public class ContentConverterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userName") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String inputText = request.getParameter("inputText");
        String convertType = request.getParameter("convertType");
        String scriptLanguage = request.getParameter("scriptLanguage");
        String normalizedType = normalizeConvertType(convertType);
        String normalizedLanguage = scriptLanguage == null || scriptLanguage.trim().isEmpty() ? "english" : scriptLanguage.trim().toLowerCase();

        if (inputText == null || inputText.trim().isEmpty()) {
            response.sendRedirect("dashboard?error=Input text cannot be empty");
            return;
        }
        if (normalizedType == null) {
            response.sendRedirect("dashboard?error=Please select PDF, PPT, or Video Explanation.");
            return;
        }

        ProcessedContent processedContent = ContentBuilder.buildProcessedContent(inputText, normalizedLanguage);

        // Store in Session for downloading and rendering
        session.setAttribute("processedContent", processedContent);
        session.setAttribute("requestedConvertType", normalizedType);
        session.setAttribute("sourceInputText", inputText);
        session.setAttribute("scriptLanguage", normalizedLanguage);
        
        // For UI rendering, serialize slides to JSON
        Gson gson = new Gson();
        String slidesJson = gson.toJson(processedContent.getSlides());
        session.setAttribute("slidesJson", slidesJson);
        
        // Generate file name
        String fileName = generateFileName(inputText, normalizedType);
        String contentType = getContentType(normalizedType);
        byte[] generatedBytes = generateOutputBytes(normalizedType, inputText, processedContent, (String) session.getAttribute("userName"), normalizedLanguage);
        session.setAttribute("generatedFileName", fileName);
        session.setAttribute("generatedFileBytes", generatedBytes);
        session.setAttribute("generatedContentType", contentType);
        session.removeAttribute("generatedConversionId");
        
        // Save project and track conversion
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId != null) {
            saveProject(session, inputText, processedContent, slidesJson, normalizedType, normalizedLanguage);
            int conversionId = ConversionTracker.trackConversion(userId, normalizedType, fileName, contentType, generatedBytes);
            session.setAttribute("generatedConversionId", conversionId);
        }

        // Forward to results page
        request.getRequestDispatcher("result.jsp").forward(request, response);
    }

    private String normalizeConvertType(String convertType) {
        if ("pdf".equalsIgnoreCase(convertType)) {
            return "pdf";
        }
        if ("ppt".equalsIgnoreCase(convertType)) {
            return "ppt";
        }
        if ("script".equalsIgnoreCase(convertType) || "video".equalsIgnoreCase(convertType)) {
            return "script";
        }
        return null;
    }

    private byte[] generateOutputBytes(String convertType, String inputText, ProcessedContent content, String userName, String language) {
        if ("pdf".equalsIgnoreCase(convertType)) {
            return PDFGenerator.generatePDFNotes(createProjectName(inputText), inputText);
        }
        if ("ppt".equalsIgnoreCase(convertType)) {
            return PPTGenerator.generatePPT(content.getSlides(), userName);
        }
        return ContentBuilder.buildVideoExplanation(inputText, language).getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    private String getContentType(String convertType) {
        if ("pdf".equalsIgnoreCase(convertType)) {
            return "application/pdf";
        }
        if ("ppt".equalsIgnoreCase(convertType)) {
            return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
        }
        return "text/plain; charset=UTF-8";
    }

    private void saveProject(HttpSession session, String inputText, ProcessedContent content, String slidesJson, String convertType, String scriptLanguage) {
        Object userIdObject = session.getAttribute("userId");
        if (!(userIdObject instanceof Integer)) {
            return;
        }

        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                return;
            }

            String sql = "INSERT INTO history (user_id, project_name, output_type, script_language, input_text, generated_notes, generated_ppt_json, generated_script) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, (Integer) userIdObject);
                statement.setString(2, createProjectName(inputText));
                statement.setString(3, convertType);
                statement.setString(4, scriptLanguage == null || scriptLanguage.trim().isEmpty() ? "english" : scriptLanguage.trim());
                statement.setString(5, inputText);
                statement.setString(6, content.getNotes());
                statement.setString(7, slidesJson);
                statement.setString(8, content.getScript());
                statement.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("Could not save project history: " + e.getMessage());
        }
    }

    private String createProjectName(String inputText) {
        String text = inputText == null ? "Untitled Project" : inputText.trim().replaceAll("\\s+", " ");
        if (text.length() > 60) {
            return text.substring(0, 60);
        }
        return text.isEmpty() ? "Untitled Project" : text;
    }

    private String generateFileName(String inputText, String convertType) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String timestamp = sdf.format(new Date());
        
        String baseName = inputText == null ? "content" : inputText.trim().replaceAll("[^a-zA-Z0-9]", "_").toLowerCase();
        if (baseName.length() > 30) {
            baseName = baseName.substring(0, 30);
        }
        
        String extension = "pdf";
        if ("ppt".equalsIgnoreCase(convertType)) {
            extension = "pptx";
        } else if ("script".equalsIgnoreCase(convertType)) {
            extension = "txt";
        }
        
        return baseName + "_" + timestamp + "." + extension;
    }
}
