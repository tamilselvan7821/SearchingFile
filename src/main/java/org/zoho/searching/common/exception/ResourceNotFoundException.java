package org.zoho.searching.common.exception;

import org.zoho.searching.config.Constants;

/**
 * Thrown when requested resource is not found.
 * Typically results in HTTP 404 response.
 */
public class ResourceNotFoundException extends ApplicationException {

    private final String resourceType;
    private final String resourceId;

    /**
     * Creates exception for missing resource.
     * 
     * @param resourceType Type of resource (e.g., "User", "Document")
     * @param resourceId Identifier of resource
     */
    public ResourceNotFoundException(String resourceType, String resourceId) {
        super(
            String.format("%s with id '%s' not found", resourceType, resourceId),
            Constants.ERROR_USER_NOT_FOUND
        );
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }

    public String getResourceType() {
        return resourceType;
    }

    public String getResourceId() {
        return resourceId;
    }
}

