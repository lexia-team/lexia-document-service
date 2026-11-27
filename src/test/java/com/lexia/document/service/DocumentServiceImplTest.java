package com.lexia.document.service;

import com.lexia.document.dto.CreateDocumentRequest;
import com.lexia.document.dto.DocumentResponse;
import com.lexia.document.dto.UpdateDocumentStatusRequest;
import com.lexia.document.exception.InvalidDocumentStateException;
import com.lexia.document.exception.ResourceNotFoundException;
import com.lexia.document.model.Document;
import com.lexia.document.model.DocumentStatus;
import com.lexia.document.model.DocumentType;
import com.lexia.document.repository.DocumentRepository;
import com.lexia.document.service.impl.DocumentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceImplTest {

    @Mock
    private DocumentRepository documentRepository;

    @InjectMocks
    private DocumentServiceImpl documentService;

    private Document sampleDocument;
    private CreateDocumentRequest sampleCreateRequest;

    @BeforeEach
    void setUp() {
        sampleDocument = Document.builder()
                .id(1L)
                .documentCode("DOC-2026-1234")
                .citizenId("citizen-uuid-1")
                .title("Tutela por Salud")
                .description("Entrega prioritaria de medicamentos")
                .documentType(DocumentType.WRIT_OF_PROTECTION)
                .status(DocumentStatus.DRAFT)
                .fileUrl("https://storage.lexia.com/docs/tutela.pdf")
                .fileFormat("PDF")
                .fileSizeBytes(102400L)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        sampleCreateRequest = CreateDocumentRequest.builder()
                .citizenId("citizen-uuid-1")
                .title("Tutela por Salud")
                .description("Entrega prioritaria de medicamentos")
                .documentType(DocumentType.WRIT_OF_PROTECTION)
                .fileUrl("https://storage.lexia.com/docs/tutela.pdf")
                .fileFormat("PDF")
                .fileSizeBytes(102400L)
                .build();
    }

    @Test
    @DisplayName("Should successfully create a legal document with unique code and DRAFT status")
    void shouldCreateDocumentSuccessfully() {
        when(documentRepository.existsByDocumentCode(anyString())).thenReturn(false);
        when(documentRepository.save(any(Document.class))).thenAnswer(invocation -> {
            Document doc = invocation.getArgument(0);
            doc.setId(1L);
            return doc;
        });

        DocumentResponse response = documentService.createDocument(sampleCreateRequest);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getDocumentCode()).startsWith("DOC-2026-");
        assertThat(response.getStatus()).isEqualTo(DocumentStatus.DRAFT);
        assertThat(response.getCitizenId()).isEqualTo("citizen-uuid-1");
        verify(documentRepository, times(1)).save(any(Document.class));
    }

    @Test
    @DisplayName("Should retrieve document by ID when it exists")
    void shouldFindDocumentByIdWhenExists() {
        when(documentRepository.findById(1L)).thenReturn(Optional.of(sampleDocument));

        DocumentResponse response = documentService.getDocumentById(1L);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getDocumentCode()).isEqualTo("DOC-2026-1234");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when document ID does not exist")
    void shouldThrowExceptionWhenIdNotFound() {
        when(documentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentService.getDocumentById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Document not found with ID: 99");
    }

    @Test
    @DisplayName("Should retrieve document by unique code when it exists")
    void shouldFindDocumentByCodeWhenExists() {
        when(documentRepository.findByDocumentCode("DOC-2026-1234")).thenReturn(Optional.of(sampleDocument));

        DocumentResponse response = documentService.getDocumentByCode("DOC-2026-1234");

        assertThat(response).isNotNull();
        assertThat(response.getDocumentCode()).isEqualTo("DOC-2026-1234");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when document code is not found")
    void shouldThrowExceptionWhenCodeNotFound() {
        when(documentRepository.findByDocumentCode("DOC-NONE")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentService.getDocumentByCode("DOC-NONE"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Document not found with code: DOC-NONE");
    }

    @Test
    @DisplayName("Should return list of documents by citizen ID")
    void shouldFindDocumentsByCitizenId() {
        when(documentRepository.findByCitizenId("citizen-uuid-1")).thenReturn(List.of(sampleDocument));

        List<DocumentResponse> list = documentService.getDocumentsByCitizenId("citizen-uuid-1");

        assertThat(list).hasSize(1);
        assertThat(list.get(0).getCitizenId()).isEqualTo("citizen-uuid-1");
    }

    @Test
    @DisplayName("Should filter documents by status")
    void shouldFilterDocumentsByStatus() {
        when(documentRepository.findByStatus(DocumentStatus.DRAFT)).thenReturn(List.of(sampleDocument));

        List<DocumentResponse> list = documentService.getDocumentsByStatus(DocumentStatus.DRAFT);

        assertThat(list).hasSize(1);
        assertThat(list.get(0).getStatus()).isEqualTo(DocumentStatus.DRAFT);
    }

    @Test
    @DisplayName("Should update document status successfully")
    void shouldUpdateDocumentStatus() {
        UpdateDocumentStatusRequest updateRequest = UpdateDocumentStatusRequest.builder()
                .status(DocumentStatus.APPROVED)
                .build();

        when(documentRepository.findById(1L)).thenReturn(Optional.of(sampleDocument));
        when(documentRepository.save(any(Document.class))).thenAnswer(inv -> inv.getArgument(0));

        DocumentResponse response = documentService.updateDocumentStatus(1L, updateRequest);

        assertThat(response.getStatus()).isEqualTo(DocumentStatus.APPROVED);
        verify(documentRepository, times(1)).save(sampleDocument);
    }

    @Test
    @DisplayName("Should reject an invalid status transition (ARCHIVED is terminal)")
    void shouldRejectInvalidStatusTransition() {
        sampleDocument.setStatus(DocumentStatus.ARCHIVED);
        UpdateDocumentStatusRequest updateRequest = UpdateDocumentStatusRequest.builder()
                .status(DocumentStatus.DRAFT)
                .build();
        when(documentRepository.findById(1L)).thenReturn(Optional.of(sampleDocument));

        assertThatThrownBy(() -> documentService.updateDocumentStatus(1L, updateRequest))
                .isInstanceOf(InvalidDocumentStateException.class)
                .hasMessageContaining("Invalid status transition from ARCHIVED to DRAFT");
        verify(documentRepository, never()).save(any(Document.class));
    }

    @Test
    @DisplayName("Should delete document successfully")
    void shouldDeleteDocumentSuccessfully() {
        when(documentRepository.findById(1L)).thenReturn(Optional.of(sampleDocument));
        doNothing().when(documentRepository).delete(sampleDocument);

        documentService.deleteDocument(1L);

        verify(documentRepository, times(1)).delete(sampleDocument);
    }
}
