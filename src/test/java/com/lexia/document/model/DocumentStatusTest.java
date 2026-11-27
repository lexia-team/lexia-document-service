package com.lexia.document.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentStatusTest {

    @Test
    @DisplayName("DRAFT can move to UNDER_REVIEW, APPROVED or ARCHIVED but not stay DRAFT")
    void draftTransitions() {
        assertThat(DocumentStatus.DRAFT.canTransitionTo(DocumentStatus.UNDER_REVIEW)).isTrue();
        assertThat(DocumentStatus.DRAFT.canTransitionTo(DocumentStatus.APPROVED)).isTrue();
        assertThat(DocumentStatus.DRAFT.canTransitionTo(DocumentStatus.ARCHIVED)).isTrue();
        assertThat(DocumentStatus.DRAFT.canTransitionTo(DocumentStatus.DRAFT)).isFalse();
    }

    @Test
    @DisplayName("APPROVED can only be archived")
    void approvedTransitions() {
        assertThat(DocumentStatus.APPROVED.canTransitionTo(DocumentStatus.ARCHIVED)).isTrue();
        assertThat(DocumentStatus.APPROVED.canTransitionTo(DocumentStatus.DRAFT)).isFalse();
    }

    @Test
    @DisplayName("ARCHIVED is a terminal state")
    void archivedIsTerminal() {
        for (DocumentStatus target : DocumentStatus.values()) {
            assertThat(DocumentStatus.ARCHIVED.canTransitionTo(target)).isFalse();
        }
    }
}
