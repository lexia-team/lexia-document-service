package com.lexia.document.service.impl;

import com.lexia.document.dto.CreateDocumentRequest;
import com.lexia.document.dto.DocumentResponse;
import com.lexia.document.dto.UpdateDocumentStatusRequest;
import com.lexia.document.exception.InvalidDocumentStateException;
import com.lexia.document.exception.ResourceNotFoundException;
import com.lexia.document.model.Document;
import com.lexia.document.model.DocumentStatus;
import com.lexia.document.repository.DocumentRepository;
import com.lexia.document.service.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Business logic implementation for managing legal documents.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;

    @Override
    @Transactional
    public DocumentResponse createDocument(CreateDocumentRequest request) {
        String documentCode = generateUniqueDocumentCode();

        Document document = Document.builder()
                .documentCode(documentCode)
                .citizenId(request.getCitizenId())
                .title(request.getTitle())
                .description(request.getDescription())
                .documentType(request.getDocumentType())
                .status(DocumentStatus.DRAFT)
                .fileUrl(request.getFileUrl())
                .fileFormat(request.getFileFormat())
                .fileSizeBytes(request.getFileSizeBytes())
                .build();

        Document savedDocument = documentRepository.save(document);
        log.info("Legal document created successfully with code: {}", savedDocument.getDocumentCode());

        return mapToResponse(savedDocument);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getAllDocuments() {
        return documentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentResponse getDocumentById(Long id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with ID: " + id));
        return mapToResponse(document);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentResponse getDocumentByCode(String documentCode) {
        Document document = documentRepository.findByDocumentCode(documentCode)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with code: " + documentCode));
        return mapToResponse(document);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByCitizenId(String citizenId) {
        return documentRepository.findByCitizenId(citizenId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByStatus(DocumentStatus status) {
        return documentRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DocumentResponse updateDocumentStatus(Long id, UpdateDocumentStatusRequest request) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with ID: " + id));

        if (!document.getStatus().canTransitionTo(request.getStatus())) {
            throw new InvalidDocumentStateException(String.format(
                    "Invalid status transition from %s to %s. Allowed: %s",
                    document.getStatus(), request.getStatus(), document.getStatus().allowedTransitions()));
        }

        log.info("Updating document {} status from {} to {}", document.getDocumentCode(), document.getStatus(), request.getStatus());
        document.setStatus(request.getStatus());

        Document updated = documentRepository.save(document);
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteDocument(Long id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with ID: " + id));
        documentRepository.delete(document);
        log.info("Document deleted with ID: {}", id);
    }

    /**
     * Generates a unique legal tracking code format: DOC-YYYY-XXXX
     */
    private String generateUniqueDocumentCode() {
        int currentYear = Year.now().getValue();
        String code;
        int attempts = 0;
        do {
            int randomSuffix = ThreadLocalRandom.current().nextInt(1000, 9999);
            code = String.format("DOC-%d-%04d", currentYear, randomSuffix);
            attempts++;
            if (attempts > 50) {
                code = String.format("DOC-%d-%06d", currentYear, ThreadLocalRandom.current().nextInt(100000, 999999));
                break;
            }
        } while (documentRepository.existsByDocumentCode(code));

        return code;
    }

    /**
     * Maps Entity to Response DTO
     */
    private DocumentResponse mapToResponse(Document doc) {
        return DocumentResponse.builder()
                .id(doc.getId())
                .documentCode(doc.getDocumentCode())
                .citizenId(doc.getCitizenId())
                .title(doc.getTitle())
                .description(doc.getDescription())
                .documentType(doc.getDocumentType())
                .status(doc.getStatus())
                .fileUrl(doc.getFileUrl())
                .fileFormat(doc.getFileFormat())
                .fileSizeBytes(doc.getFileSizeBytes())
                .createdAt(doc.getCreatedAt())
                .updatedAt(doc.getUpdatedAt())
                .build();
    }
}
