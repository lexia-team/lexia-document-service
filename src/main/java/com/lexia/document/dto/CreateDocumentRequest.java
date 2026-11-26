package com.lexia.document.dto;

import com.lexia.document.model.DocumentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Request payload for creating a new legal document.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Payload to register a new legal document in LexIA")
public class CreateDocumentRequest {

    @NotBlank(message = "Citizen ID is required")
    @Size(max = 36, message = "Citizen ID must not exceed 36 characters")
    @Schema(description = "Unique identifier of the citizen (UUID)", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String citizenId;

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
    @Schema(description = "Formal title of the legal document", example = "Accion de Tutela por Derecho a la Salud")
    private String title;

    @Schema(description = "Detailed summary or brief description of document content", example = "Solicitud urgente para entrega de medicamentos vitales no suministrados por la EPS")
    private String description;

    @NotNull(message = "Document type is required")
    @Schema(description = "Category of the legal document", example = "WRIT_OF_PROTECTION")
    private DocumentType documentType;

    @Size(max = 500, message = "File URL must not exceed 500 characters")
    @Schema(description = "Secure storage URL or local reference path", example = "https://storage.lexia.com/docs/tutela-salud-2026.pdf")
    private String fileUrl;

    @Size(max = 20, message = "File format must not exceed 20 characters")
    @Schema(description = "File extension or format", example = "PDF")
    private String fileFormat;

    @Schema(description = "Size of the file in bytes", example = "204800")
    private Long fileSizeBytes;
}
