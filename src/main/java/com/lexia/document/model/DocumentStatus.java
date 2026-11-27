package com.lexia.document.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Lifecycle statuses for a legal document in LexIA, with the allowed transitions.
 */
public enum DocumentStatus {
    DRAFT,          // Initial draft stage
    UNDER_REVIEW,   // Under legal evaluation or AI review
    APPROVED,       // Approved and ready for formal filing
    ARCHIVED;       // Inactive or closed document (terminal state)

    /**
     * Returns the statuses this status is allowed to move to.
     */
    public Set<DocumentStatus> allowedTransitions() {
        return switch (this) {
            case DRAFT -> EnumSet.of(UNDER_REVIEW, APPROVED, ARCHIVED);
            case UNDER_REVIEW -> EnumSet.of(DRAFT, APPROVED, ARCHIVED);
            case APPROVED -> EnumSet.of(ARCHIVED);
            case ARCHIVED -> EnumSet.noneOf(DocumentStatus.class);
        };
    }

    public boolean canTransitionTo(DocumentStatus target) {
        return allowedTransitions().contains(target);
    }
}
