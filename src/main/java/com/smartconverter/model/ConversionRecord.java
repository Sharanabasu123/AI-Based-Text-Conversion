package com.smartconverter.model;

import java.sql.Timestamp;

public class ConversionRecord {
    private final int id;
    private final String fileName;
    private final String conversionType;
    private final Timestamp createdAt;

    public ConversionRecord(int id, String fileName, String conversionType, Timestamp createdAt) {
        this.id = id;
        this.fileName = fileName;
        this.conversionType = conversionType;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public String getFileName() {
        return fileName;
    }

    public String getConversionType() {
        return conversionType;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }
}
