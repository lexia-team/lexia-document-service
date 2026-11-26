package com.lexia.document.dto;

import com.lexia.document.model.DocumentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Request payload for updating the status of an existing legal document.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Payload to update the lifecycle status of a legal document")
public class UpdateDocumentStatusRequest {

    @NotNull(message = "Document status is required")
    @Schema(description = "New document lifecycle status", example = "APPROVED")
    private DocumentStatus status;
}
