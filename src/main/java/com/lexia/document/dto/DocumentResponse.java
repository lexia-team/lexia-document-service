package com.lexia.document.dto;

import com.lexia.document.model.DocumentStatus;
import com.lexia.document.model.DocumentType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Response payload representing a legal document record.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Details of a legal document in LexIA")
public class DocumentResponse {

    @Schema(description = "Internal database ID", example = "1")
    private Long id;

    @Schema(description = "Unique legal document tracking code", example = "DOC-2026-7842")
    private String documentCode;

    @Schema(description = "Owner citizen ID", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String citizenId;

    @Schema(description = "Document title", example = "Accion de Tutela por Derecho a la Salud")
    private String title;

    @Schema(description = "Summary of document", example = "Solicitud urgente para entrega de medicamentos vitales no suministrados por la EPS")
    private String description;

    @Schema(description = "Document type", example = "WRIT_OF_PROTECTION")
    private DocumentType documentType;

    @Schema(description = "Current lifecycle status", example = "DRAFT")
    private DocumentStatus status;

    @Schema(description = "File storage URL", example = "https://storage.lexia.com/docs/tutela-salud-2026.pdf")
    private String fileUrl;

    @Schema(description = "File format", example = "PDF")
    private String fileFormat;

    @Schema(description = "File size in bytes", example = "204800")
    private Long fileSizeBytes;

    @Schema(description = "Timestamp when document was registered")
    private LocalDateTime createdAt;

    @Schema(description = "Timestamp when document was last modified")
    private LocalDateTime updatedAt;
}
