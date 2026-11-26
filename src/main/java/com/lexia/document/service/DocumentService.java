package com.lexia.document.service;

import com.lexia.document.dto.CreateDocumentRequest;
import com.lexia.document.dto.DocumentResponse;
import com.lexia.document.dto.UpdateDocumentStatusRequest;
import com.lexia.document.model.DocumentStatus;

import java.util.List;

/**
 * Service contract defining business operations for legal documents.
 */
public interface DocumentService {

    DocumentResponse createDocument(CreateDocumentRequest request);

    List<DocumentResponse> getAllDocuments();

    DocumentResponse getDocumentById(Long id);

    DocumentResponse getDocumentByCode(String documentCode);

    List<DocumentResponse> getDocumentsByCitizenId(String citizenId);

    List<DocumentResponse> getDocumentsByStatus(DocumentStatus status);

    DocumentResponse updateDocumentStatus(Long id, UpdateDocumentStatusRequest request);

    void deleteDocument(Long id);
}
