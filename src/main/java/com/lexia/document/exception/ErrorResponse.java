package com.lexia.document.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standardized API Error Response following RFC 7807 problem details semantics.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standardized error response structure")
public class ErrorResponse {

    @Schema(description = "Timestamp when the error occurred", example = "2026-11-26T20:45:00")
    private LocalDateTime timestamp;

    @Schema(description = "HTTP Status Code", example = "404")
    private int status;

    @Schema(description = "HTTP Status Reason", example = "Not Found")
    private String error;

    @Schema(description = "Detailed human-readable error message", example = "Document not found with ID: 99")
    private String message;

    @Schema(description = "Requested request path", example = "/api/v1/documents/99")
    private String path;

    @Schema(description = "Field-level validation error details, if applicable")
    private Map<String, String> validationErrors;
}
