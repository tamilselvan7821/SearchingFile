package org.zoho.searching.common.validation;

import java.util.*;

/**
 * Holds validation results with detailed error information.
 * Allows collect multiple validation errors before throwing exception.
 * Enables comprehensive validation feedback to client.
 */
public class ValidationResult {
    private boolean valid;
    private Map<String, List<String>> fieldErrors;
    private List<String> globalErrors;

    public ValidationResult() {
        this.valid = true;
        this.fieldErrors = new HashMap<>();
        this.globalErrors = new ArrayList<>();
    }

    /**
     * Adds field-level error.
     */
    public void addError(String fieldName, String errorMessage) {
        this.valid = false;
        this.fieldErrors.computeIfAbsent(fieldName, k -> new ArrayList<>())
                .add(errorMessage);
    }

    /**
     * Adds global error (not tied to specific field).
     */
    public void addGlobalError(String errorMessage) {
        this.valid = false;
        this.globalErrors.add(errorMessage);
    }

    /**
     * Checks if there are errors for specific field.
     */
    public boolean hasErrors(String fieldName) {
        return fieldErrors.containsKey(fieldName) && !fieldErrors.get(fieldName).isEmpty();
    }

    public boolean isValid() {
        return valid;
    }

    public Map<String, List<String>> getFieldErrors() {
        return fieldErrors;
    }

    public List<String> getGlobalErrors() {
        return globalErrors;
    }

    public List<String> getErrors(String fieldName) {
        return fieldErrors.getOrDefault(fieldName, Collections.emptyList());
    }

    /**
     * Gets all errors (field + global) as single list.
     */
    public List<String> getAllErrors() {
        List<String> allErrors = new ArrayList<>(globalErrors);
        fieldErrors.values().forEach(allErrors::addAll);
        return allErrors;
    }

    @Override
    public String toString() {
        return "ValidationResult{" +
                "valid=" + valid +
                ", fieldErrors=" + fieldErrors +
                ", globalErrors=" + globalErrors +
                '}';
    }
}

