package org.zoho.searching.common.exception;

import org.zoho.searching.config.Constants;

/**
 * Thrown when input validation fails.
 * Contains detailed validation errors for each field.
 */
public class ValidationException extends ApplicationException {

    private final java.util.Map<String, java.util.List<String>> fieldErrors;

    /**
     * Creates validation exception with field-level errors.
     * 
     * @param message Overall validation failure message
     * @param fieldErrors Map of field names to list of error messages
     */
    public ValidationException(String message, java.util.Map<String, java.util.List<String>> fieldErrors) {
        super(message, Constants.ERROR_VALIDATION_FAILED);
        this.fieldErrors = fieldErrors;
    }

    /**
     * Creates validation exception with single field error.
     */
    public ValidationException(String fieldName, String errorMessage) {
        super(String.format("Validation failed: %s", fieldName), Constants.ERROR_VALIDATION_FAILED);
        this.fieldErrors = new java.util.HashMap<>();
        this.fieldErrors.put(fieldName, java.util.Arrays.asList(errorMessage));
    }

    public java.util.Map<String, java.util.List<String>> getFieldErrors() {
        return fieldErrors;
    }
}

