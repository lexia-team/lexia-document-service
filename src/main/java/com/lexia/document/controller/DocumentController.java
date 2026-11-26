package com.lexia.document.controller;

import com.lexia.document.dto.CreateDocumentRequest;
import com.lexia.document.dto.DocumentResponse;
import com.lexia.document.dto.UpdateDocumentStatusRequest;
import com.lexia.document.model.DocumentStatus;
import com.lexia.document.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * REST Controller exposing endpoints for managing legal documents.
 */
@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
@Tag(name = "Legal Documents", description = "Endpoints for managing legal documents, case files, and attachments")
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping
    @Operation(summary = "Register a new legal document", description = "Creates a new document record, generates a unique code (DOC-YYYY-XXXX), and sets initial status to DRAFT.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Document registered successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error in request payload")
    })
    public ResponseEntity<DocumentResponse> createDocument(@Valid @RequestBody CreateDocumentRequest request) {
        DocumentResponse response = documentService.createDocument(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List all documents", description = "Retrieves all registered legal documents in the system.")
    @ApiResponse(responseCode = "200", description = "List of documents retrieved successfully")
    public ResponseEntity<List<DocumentResponse>> getAllDocuments() {
        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get document by ID", description = "Retrieves a document by its internal primary key ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Document found"),
            @ApiResponse(responseCode = "404", description = "Document not found")
    })
    public ResponseEntity<DocumentResponse> getDocumentById(@PathVariable Long id) {
        return ResponseEntity.ok(documentService.getDocumentById(id));
    }

    @GetMapping("/code/{documentCode}")
    @Operation(summary = "Get document by unique code", description = "Retrieves a legal document by its official tracking code (e.g., DOC-2026-7842).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Document found"),
            @ApiResponse(responseCode = "404", description = "Document not found")
    })
    public ResponseEntity<DocumentResponse> getDocumentByCode(@PathVariable String documentCode) {
        return ResponseEntity.ok(documentService.getDocumentByCode(documentCode));
    }

    @GetMapping("/citizen/{citizenId}")
    @Operation(summary = "Get documents by citizen ID", description = "Retrieves all legal documents belonging to a specific citizen.")
    @ApiResponse(responseCode = "200", description = "Citizen documents retrieved successfully")
    public ResponseEntity<List<DocumentResponse>> getDocumentsByCitizenId(@PathVariable String citizenId) {
        return ResponseEntity.ok(documentService.getDocumentsByCitizenId(citizenId));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Filter documents by status", description = "Retrieves documents filtered by lifecycle status (DRAFT, UNDER_REVIEW, APPROVED, ARCHIVED).")
    @ApiResponse(responseCode = "200", description = "Filtered documents retrieved successfully")
    public ResponseEntity<List<DocumentResponse>> getDocumentsByStatus(@PathVariable DocumentStatus status) {
        return ResponseEntity.ok(documentService.getDocumentsByStatus(status));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update document status", description = "Updates the lifecycle status of a document (e.g. from DRAFT to APPROVED).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status updated successfully"),
            @ApiResponse(responseCode = "404", description = "Document not found"),
            @ApiResponse(responseCode = "400", description = "Invalid status provided")
    })
    public ResponseEntity<DocumentResponse> updateDocumentStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDocumentStatusRequest request) {
        return ResponseEntity.ok(documentService.updateDocumentStatus(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete document", description = "Deletes a document record by ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Document deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Document not found")
    })
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id) {
        documentService.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
}
