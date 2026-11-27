package com.lexia.document.repository;

import com.lexia.document.model.Document;
import com.lexia.document.model.DocumentStatus;
import com.lexia.document.model.DocumentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test against a REAL MySQL database (separate test schema).
 * It runs the Flyway migration and Hibernate schema validation (ddl-auto=validate),
 * then exercises the repository queries.
 * Connection can be overridden with TEST_DB_URL, TEST_DB_USERNAME and TEST_DB_PASSWORD.
 */
@SpringBootTest
class DocumentRepositoryIntegrationTest {

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> env("TEST_DB_URL",
                "jdbc:mysql://localhost:3306/lexia_document_test_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"));
        registry.add("spring.datasource.username", () -> env("TEST_DB_USERNAME", "root"));
        registry.add("spring.datasource.password", () -> env("TEST_DB_PASSWORD", "CrIstian3434."));
    }

    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Document newDocument(String citizenId, DocumentStatus status) {
        return Document.builder()
                .documentCode("DOC-IT-" + UUID.randomUUID().toString().substring(0, 8))
                .citizenId(citizenId)
                .title("Integration test document")
                .documentType(DocumentType.CONTRACT)
                .status(status)
                .build();
    }

    @Test
    @DisplayName("Flyway should have applied V1 and created the documents table")
    void flywayShouldApplyMigration() {
        Integer applied = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '1' AND success = 1", Integer.class);
        assertThat(applied).isEqualTo(1);
    }

    @Test
    @DisplayName("Should persist a document and fill audit timestamps")
    void shouldSaveAndSetTimestamps() {
        Document saved = documentRepository.save(newDocument(UUID.randomUUID().toString(), DocumentStatus.DRAFT));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should find by document code and check existence")
    void shouldFindByDocumentCode() {
        Document saved = documentRepository.save(newDocument(UUID.randomUUID().toString(), DocumentStatus.DRAFT));

        Optional<Document> found = documentRepository.findByDocumentCode(saved.getDocumentCode());

        assertThat(found).isPresent();
        assertThat(documentRepository.existsByDocumentCode(saved.getDocumentCode())).isTrue();
        assertThat(documentRepository.existsByDocumentCode("DOC-DOES-NOT-EXIST")).isFalse();
    }

    @Test
    @DisplayName("Should list only the documents of the given citizen")
    void shouldFindByCitizenId() {
        String citizenId = UUID.randomUUID().toString();
        documentRepository.save(newDocument(citizenId, DocumentStatus.DRAFT));
        documentRepository.save(newDocument(citizenId, DocumentStatus.APPROVED));
        documentRepository.save(newDocument(UUID.randomUUID().toString(), DocumentStatus.DRAFT));

        List<Document> result = documentRepository.findByCitizenId(citizenId);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(d -> d.getCitizenId().equals(citizenId));
    }

    @Test
    @DisplayName("Should filter by status")
    void shouldFindByStatus() {
        Document archived = documentRepository.save(newDocument(UUID.randomUUID().toString(), DocumentStatus.ARCHIVED));

        List<Document> result = documentRepository.findByStatus(DocumentStatus.ARCHIVED);

        assertThat(result).extracting(Document::getId).contains(archived.getId());
    }
}
