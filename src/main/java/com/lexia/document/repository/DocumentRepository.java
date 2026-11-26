package com.lexia.document.repository;

import com.lexia.document.model.Document;
import com.lexia.document.model.DocumentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Data access repository for Document entities.
 */
@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    Optional<Document> findByDocumentCode(String documentCode);

    List<Document> findByCitizenId(String citizenId);

    List<Document> findByStatus(DocumentStatus status);

    boolean existsByDocumentCode(String documentCode);
}
