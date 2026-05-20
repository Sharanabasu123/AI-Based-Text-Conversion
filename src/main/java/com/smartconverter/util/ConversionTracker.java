package com.smartconverter.util;

import com.smartconverter.model.ConversionRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConversionTracker {
    
    /**
     * Track a conversion in the database
     */
    public static void trackConversion(int userId, String conversionType, String fileName) {
        trackConversion(userId, conversionType, fileName, null, null);
    }

    public static int trackConversion(int userId, String conversionType, String fileName, String contentType, byte[] fileData) {
        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) return -1;
            
            String sql = "INSERT INTO conversions (user_id, conversion_type, file_name, content_type, file_data) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, userId);
                stmt.setString(2, conversionType);
                stmt.setString(3, fileName);
                stmt.setString(4, contentType);
                stmt.setBytes(5, fileData);
                stmt.executeUpdate();

                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Could not track conversion: " + e.getMessage());
        }
        return -1;
    }
    
    /**
     * Track a download in the database
     */
    public static void trackDownload(int userId, String fileName) {
        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) return;
            
            String checkSql = "SELECT id, download_count FROM downloads WHERE user_id = ? AND file_name = ?";
            try (PreparedStatement checkStmt = connection.prepareStatement(checkSql)) {
                checkStmt.setInt(1, userId);
                checkStmt.setString(2, fileName);
                ResultSet rs = checkStmt.executeQuery();
                
                if (rs.next()) {
                    int id = rs.getInt("id");
                    int count = rs.getInt("download_count");
                    
                    String updateSql = "UPDATE downloads SET download_count = ?, last_downloaded = CURRENT_TIMESTAMP WHERE id = ?";
                    try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
                        updateStmt.setInt(1, count + 1);
                        updateStmt.setInt(2, id);
                        updateStmt.executeUpdate();
                    }
                } else {
                    String insertSql = "INSERT INTO downloads (user_id, file_name, download_count) VALUES (?, ?, 1)";
                    try (PreparedStatement insertStmt = connection.prepareStatement(insertSql)) {
                        insertStmt.setInt(1, userId);
                        insertStmt.setString(2, fileName);
                        insertStmt.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Could not track download: " + e.getMessage());
        }
    }
    
    /**
     * Get conversion statistics for a user
     */
    public static Map<String, Integer> getUserStats(int userId) {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("pdfCount", 0);
        stats.put("pptCount", 0);
        stats.put("scriptCount", 0);
        stats.put("totalDownloads", 0);
        stats.put("totalConversions", 0);
        stats.put("thisMonthConversions", 0);
        
        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) return stats;
            
            // Get conversion counts
            String conversionSql = "SELECT conversion_type, COUNT(*) as count FROM conversions WHERE user_id = ? GROUP BY conversion_type";
            try (PreparedStatement stmt = connection.prepareStatement(conversionSql)) {
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();
                
                int totalConv = 0;
                while (rs.next()) {
                    String type = rs.getString("conversion_type");
                    int count = rs.getInt("count");
                    totalConv += count;
                    
                    if ("pdf".equalsIgnoreCase(type)) {
                        stats.put("pdfCount", count);
                    } else if ("ppt".equalsIgnoreCase(type)) {
                        stats.put("pptCount", count);
                    } else if ("script".equalsIgnoreCase(type) || "video".equalsIgnoreCase(type)) {
                        stats.put("scriptCount", count);
                    }
                }
                stats.put("totalConversions", totalConv);
            }
            
            // Get download count
            String downloadSql = "SELECT SUM(download_count) as total FROM downloads WHERE user_id = ?";
            try (PreparedStatement stmt = connection.prepareStatement(downloadSql)) {
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();
                
                if (rs.next()) {
                    int total = rs.getInt("total");
                    stats.put("totalDownloads", total);
                }
            }

            String monthSql = "SELECT COUNT(*) as total FROM conversions WHERE user_id = ? AND created_at >= DATE_FORMAT(CURRENT_DATE, '%Y-%m-01')";
            try (PreparedStatement stmt = connection.prepareStatement(monthSql)) {
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    stats.put("thisMonthConversions", rs.getInt("total"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Could not get user stats: " + e.getMessage());
        }
        
        return stats;
    }

    public static List<ConversionRecord> getRecentConversions(int userId, int limit) {
        List<ConversionRecord> records = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) return records;

            String sql = "SELECT id, file_name, conversion_type, created_at FROM conversions WHERE user_id = ? ORDER BY created_at DESC LIMIT ?";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, userId);
                stmt.setInt(2, limit);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        records.add(new ConversionRecord(
                                rs.getInt("id"),
                                rs.getString("file_name"),
                                rs.getString("conversion_type"),
                                rs.getTimestamp("created_at")
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Could not get recent conversions: " + e.getMessage());
        }
        return records;
    }

    public static StoredFile getStoredFile(int userId, int conversionId) {
        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) return null;

            String sql = "SELECT file_name, content_type, file_data FROM conversions WHERE id = ? AND user_id = ?";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, conversionId);
                stmt.setInt(2, userId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        byte[] data = rs.getBytes("file_data");
                        if (data == null || data.length == 0) {
                            return null;
                        }
                        return new StoredFile(rs.getString("file_name"), rs.getString("content_type"), data);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Could not read stored file: " + e.getMessage());
        }
        return null;
    }

    public static final class StoredFile {
        private final String fileName;
        private final String contentType;
        private final byte[] data;

        public StoredFile(String fileName, String contentType, byte[] data) {
            this.fileName = fileName;
            this.contentType = contentType;
            this.data = data;
        }

        public String getFileName() {
            return fileName;
        }

        public String getContentType() {
            return contentType;
        }

        public byte[] getData() {
            return data;
        }
    }
}
