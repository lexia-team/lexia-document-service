# LexIA - Document Service (`document-service`)

Microservice dedicated to **Legal Document Management** within the **LexIA** (AI Legal Platform) ecosystem. It provides centralized custody, cataloging, lifecycle state tracking, and metadata management for citizen and lawyer legal documents.

---

## 🏛️ Microservice Architecture & Standards

- **Runtime & Language:** Java 21 LTS
- **Framework:** Spring Boot 4.x / 3.x (WebMVC, Data JPA, Validation)
- **Port:** `8086`
- **Database (Database-per-Service):** MySQL 8.0 (`lexia_document_db`)
- **Database Migration:** Flyway (`V1__create_documents_table.sql`)
- **Schema Validation:** Strict `spring.jpa.hibernate.ddl-auto=validate`
- **Interactive API Documentation:** OpenAPI 3.1 / Swagger UI at `http://localhost:8086/swagger-ui.html`
- **Codebase Language:** 100% English standards (classes, methods, DTOs, logs, and Swagger documentation)

---

## 📦 Package Structure (`com.lexia.document`)

```
com.lexia.document/
├── config/
│   └── OpenApiConfig.java              # OpenAPI 3.1 & Swagger metadata
├── controller/
│   └── DocumentController.java         # REST Controller exposing /api/v1/documents
├── dto/
│   ├── CreateDocumentRequest.java      # Validated request payload
│   ├── UpdateDocumentStatusRequest.java # Status transition payload
│   └── DocumentResponse.java           # Decoupled response contract
├── model/
│   ├── Document.java                   # JPA Entity mapped to MySQL
│   ├── DocumentType.java               # Enum: WRIT_OF_PROTECTION, PETITION, CONTRACT, etc.
│   └── DocumentStatus.java             # Enum: DRAFT, UNDER_REVIEW, APPROVED, ARCHIVED
├── repository/
│   └── DocumentRepository.java         # Spring Data JPA interface
├── service/
│   ├── DocumentService.java            # Business logic contract
│   └── impl/
│       └── DocumentServiceImpl.java    # Implementation & DOC-2026-XXXX generator
└── DocumentServiceApplication.java     # Spring Boot Entrypoint
```

---

## 🚀 REST API Endpoints

Base URL: `http://localhost:8086/api/v1/documents`

| Method | Endpoint | Description | Response Code |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/documents` | Registers a new document and generates a unique tracking code (`DOC-2026-XXXX`). | `201 Created` |
| `GET` | `/api/v1/documents` | Retrieves all registered documents. | `200 OK` |
| `GET` | `/api/v1/documents/{id}` | Finds a document by its internal database ID. | `200 OK` / `404 Not Found` |
| `GET` | `/api/v1/documents/code/{documentCode}` | Finds a document by its official legal code. | `200 OK` / `404 Not Found` |
| `GET` | `/api/v1/documents/citizen/{citizenId}` | Retrieves all documents for a specific citizen. | `200 OK` |
| `GET` | `/api/v1/documents/status/{status}` | Filters documents by lifecycle status. | `200 OK` |
| `PATCH`| `/api/v1/documents/{id}/status` | Updates the status (e.g. from `DRAFT` to `APPROVED`). | `200 OK` / `400 Bad Request` |
| `DELETE`| `/api/v1/documents/{id}` | Deletes a document record. | `204 No Content` / `404 Not Found` |

---

## 📝 Example Request Payload (`POST /api/v1/documents`)

```json
{
  "citizenId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "title": "Accion de Tutela por Derecho a la Salud",
  "description": "Solicitud urgente para entrega de medicamentos vitales para tratamiento cronico.",
  "documentType": "WRIT_OF_PROTECTION",
  "fileUrl": "https://storage.lexia.com/docs/tutela-salud-2026.pdf",
  "fileFormat": "PDF",
  "fileSizeBytes": 204800
}
```

### Example Response (`201 Created`)

```json
{
  "id": 1,
  "documentCode": "DOC-2026-4934",
  "citizenId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "title": "Accion de Tutela por Derecho a la Salud",
  "description": "Solicitud urgente para entrega de medicamentos vitales para tratamiento cronico.",
  "documentType": "WRIT_OF_PROTECTION",
  "status": "DRAFT",
  "fileUrl": "https://storage.lexia.com/docs/tutela-salud-2026.pdf",
  "fileFormat": "PDF",
  "fileSizeBytes": 204800,
  "createdAt": "2026-11-25T22:40:26.061015",
  "updatedAt": "2026-11-25T22:40:26.061520"
}
```

---

## 🧪 Testing & Execution

- **Compile:** `.\mvnw.cmd compile`
- **Run Service:** `.\mvnw.cmd spring-boot:run`
- **Swagger Documentation:** `http://localhost:8086/swagger-ui.html`

---

## Error Handling

All errors return a standardized JSON body (ErrorResponse) through GlobalExceptionHandler:

- `404 Not Found`: resource does not exist (ResourceNotFoundException).
- `400 Bad Request`: validation failure, with per-field details in alidationErrors.
- `500 Internal Server Error`: generic message, stack traces are only written to the log.

## Configuration & Profiles

- `dev` (default): SQL logging and DEBUG logs.
- `prod`: quiet logs, Swagger UI disabled.
- Database settings come from environment variables (DB_URL, DB_USERNAME, DB_PASSWORD). Copy `.env.example` to `.env` and set real values.
- Select a profile with SPRING_PROFILES_ACTIVE=prod.

## Docker

`docker compose up --build` starts MySQL (host port 3307) and the service (port 8086).

## Tests & CI

- Run tests: `.\mvnw.cmd test` (17 tests: service unit tests, controller MockMvc tests, context load).
- GitHub Actions workflow in `.github/workflows/ci.yml` builds and tests on every push and pull request.
