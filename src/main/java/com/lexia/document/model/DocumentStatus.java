package com.lexia.document.model;

/**
 * Lifecycle statuses for a legal document in LexIA.
 */
public enum DocumentStatus {
    DRAFT,          // Initial draft stage
    UNDER_REVIEW,   // Under legal evaluation or AI review
    APPROVED,       // Approved and ready for formal filing
    ARCHIVED        // Inactive or closed document
}
