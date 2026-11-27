package com.lexia.document.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.lexia.document.dto.CreateDocumentRequest;
import com.lexia.document.dto.DocumentResponse;
import com.lexia.document.dto.UpdateDocumentStatusRequest;
import com.lexia.document.exception.GlobalExceptionHandler;
import com.lexia.document.exception.ResourceNotFoundException;
import com.lexia.document.model.DocumentStatus;
import com.lexia.document.model.DocumentType;
import com.lexia.document.service.DocumentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class DocumentControllerTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @Mock
    private DocumentService documentService;

    @InjectMocks
    private DocumentController documentController;

    private DocumentResponse sampleResponse;
    private CreateDocumentRequest sampleCreateRequest;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(documentController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        sampleResponse = DocumentResponse.builder()
                .id(1L)
                .documentCode("DOC-2026-4934")
                .citizenId("a1b2c3d4-e5f6-7890-abcd-ef1234567890")
                .title("Accion de Tutela por Derecho a la Salud")
                .description("Solicitud urgente de medicamentos")
                .documentType(DocumentType.WRIT_OF_PROTECTION)
                .status(DocumentStatus.DRAFT)
                .fileUrl("https://storage.lexia.com/docs/tutela.pdf")
                .fileFormat("PDF")
                .fileSizeBytes(204800L)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        sampleCreateRequest = CreateDocumentRequest.builder()
                .citizenId("a1b2c3d4-e5f6-7890-abcd-ef1234567890")
                .title("Accion de Tutela por Derecho a la Salud")
                .description("Solicitud urgente de medicamentos")
                .documentType(DocumentType.WRIT_OF_PROTECTION)
                .fileUrl("https://storage.lexia.com/docs/tutela.pdf")
                .fileFormat("PDF")
                .fileSizeBytes(204800L)
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/documents - Should return 201 Created when valid payload")
    void shouldCreateDocumentAndReturn201() throws Exception {
        when(documentService.createDocument(any(CreateDocumentRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(post("/api/v1/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleCreateRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.documentCode").value("DOC-2026-4934"))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.title").value("Accion de Tutela por Derecho a la Salud"));
    }

    @Test
    @DisplayName("POST /api/v1/documents - Should return 400 Bad Request with standardized ErrorResponse when validation fails")
    void shouldReturn400WhenValidationFails() throws Exception {
        CreateDocumentRequest invalidRequest = CreateDocumentRequest.builder()
                .citizenId("") // Blank not allowed
                .title("A")    // Min 3 chars required
                .build();

        mockMvc.perform(post("/api/v1/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.validationErrors.citizenId").exists())
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.documentType").exists());
    }

    @Test
    @DisplayName("GET /api/v1/documents - Should return 200 OK with document list")
    void shouldGetAllDocuments() throws Exception {
        when(documentService.getAllDocuments()).thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/v1/documents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].documentCode").value("DOC-2026-4934"));
    }

    @Test
    @DisplayName("GET /api/v1/documents/code/{documentCode} - Should return 200 OK when exists")
    void shouldGetDocumentByCode() throws Exception {
        when(documentService.getDocumentByCode("DOC-2026-4934")).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/v1/documents/code/DOC-2026-4934"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentCode").value("DOC-2026-4934"));
    }

    @Test
    @DisplayName("GET /api/v1/documents/code/{documentCode} - Should return 404 Not Found with standardized ErrorResponse")
    void shouldReturn404WhenDocumentNotFound() throws Exception {
        when(documentService.getDocumentByCode("DOC-NONEXISTENT"))
                .thenThrow(new ResourceNotFoundException("Document not found with code: DOC-NONEXISTENT"));

        mockMvc.perform(get("/api/v1/documents/code/DOC-NONEXISTENT"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Document not found with code: DOC-NONEXISTENT"));
    }

    @Test
    @DisplayName("PATCH /api/v1/documents/{id}/status - Should return 200 OK on status update")
    void shouldUpdateDocumentStatus() throws Exception {
        UpdateDocumentStatusRequest updateRequest = UpdateDocumentStatusRequest.builder()
                .status(DocumentStatus.APPROVED)
                .build();

        DocumentResponse updatedResponse = DocumentResponse.builder()
                .id(1L)
                .documentCode("DOC-2026-4934")
                .status(DocumentStatus.APPROVED)
                .build();

        when(documentService.updateDocumentStatus(eq(1L), any(UpdateDocumentStatusRequest.class)))
                .thenReturn(updatedResponse);

        mockMvc.perform(patch("/api/v1/documents/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    @DisplayName("DELETE /api/v1/documents/{id} - Should return 204 No Content")
    void shouldDeleteDocument() throws Exception {
        doNothing().when(documentService).deleteDocument(1L);

        mockMvc.perform(delete("/api/v1/documents/1"))
                .andExpect(status().isNoContent());
    }
}
