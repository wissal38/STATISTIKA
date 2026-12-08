package com.ommp.statistika.exception;

/**
 * Custom exception for import validation errors
 */
public class ImportValidationException extends Exception {
    
    private final int lineNumber;
    private final String fieldName;

    public ImportValidationException(String message) {
        super(message);
        this.lineNumber = 0;
        this.fieldName = null;
    }

    public ImportValidationException(String message, Throwable cause) {
        super(message, cause);
        this.lineNumber = 0;
        this.fieldName = null;
    }

    public ImportValidationException(String message, int lineNumber) {
        super(message);
        this.lineNumber = lineNumber;
        this.fieldName = null;
    }

    public ImportValidationException(String message, int lineNumber, String fieldName) {
        super(message);
        this.lineNumber = lineNumber;
        this.fieldName = fieldName;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getFieldName() {
        return fieldName;
    }

    @Override
    public String toString() {
        if (fieldName != null) {
            return String.format("Line %d, field '%s': %s", lineNumber, fieldName, getMessage());
        }
        return String.format("Line %d: %s", lineNumber, getMessage());
    }
}
