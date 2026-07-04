## Architecture Decision: Hexagonal Architecture

Hexagonal Architecture (also known as Ports and Adapters)

### Why Hexagonal Architecture?

```
┌─────────────────────────────────────────────────────────────┐
│                    EXTERNAL WORLD                           │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐     │
│  │   REST   │  │   DB     │  │  OpenAI  │  │  Files   │     │
│  │  Client  │  │ Postgres │  │   API    │  │  System  │     │
│  └────┬─────┘  └────┬─────┘  └────┬─────┘  └────┬─────┘     │
│       │              │              │              │        │
│  ─────┼──────────────┼──────────────┼──────────────┼─────── │
│       │         ADAPTERS LAYER      │              │        │
│  ┌────▼─────┐  ┌────▼─────┐  ┌────▼─────┐  ┌────▼─────┐     │
│  │  REST    │  │   JPA    │  │  Spring  │  │  File    │     │
│  │Controllers│ │Repositories │   AI     │  │ Parsers  │     │
│  └────┬─────┘  └────┬─────┘  └────┬─────┘  └────┬─────┘     │
│       │              │              │              │        │
│  ─────┼──────────────┼──────────────┼──────────────┼─────── │
│       │           PORTS LAYER       │              │        │
│  ┌────▼──────────────▼──────────────▼──────────────▼─────┐  │
│  │                  APPLICATION CORE                     │  │
│  │                                                       │  │
│  │   ┌─────────────────────────────────────────────┐     │  │
│  │   │              DOMAIN MODEL                   │     │  │
│  │   │  User | Document | Chat | Embedding | Chunk │     │  │
│  │   └─────────────────────────────────────────────┘     │  │
│  │                                                       │  │
│  │   ┌─────────────────────────────────────────────┐     │  │
│  │   │           APPLICATION SERVICES              │     │  │
│  │   │  DocumentService | ChatService | UserService│     │  │
│  │   └─────────────────────────────────────────────┘     │  │
│  └───────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

---

## Complete Folder Structure

```
enterprise-knowledge-assistant/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/
│   │   │   │       └── enterprise/
│   │   │   │           └── knowledge/
│   │   │   │               │
│   │   │   │               ├── KnowledgeAssistantApplication.java
│   │   │   │               │
│   │   │   │               ├── domain/                          # CORE DOMAIN (innermost layer)
│   │   │   │               │   ├── model/                       # Domain entities (pure Java)
│   │   │   │               │   │   ├── user/
│   │   │   │               │   │   │   ├── User.java
│   │   │   │               │   │   │   ├── Role.java
│   │   │   │               │   │   │   └── Permission.java
│   │   │   │               │   │   ├── document/
│   │   │   │               │   │   │   ├── Document.java
│   │   │   │               │   │   │   ├── DocumentChunk.java
│   │   │   │               │   │   │   ├── DocumentStatus.java
│   │   │   │               │   │   │   └── DocumentMetadata.java
│   │   │   │               │   │   ├── chat/
│   │   │   │               │   │   │   ├── ChatSession.java
│   │   │   │               │   │   │   ├── ChatMessage.java
│   │   │   │               │   │   │   └── MessageRole.java
│   │   │   │               │   │   └── analytics/
│   │   │   │               │   │       └── AuditLog.java
│   │   │   │               │   │
│   │   │   │               │   └── port/                        # PORTS (interfaces defined by domain)
│   │   │   │               │       ├── inbound/                 # Driving ports (use cases)
│   │   │   │               │       │   ├── user/
│   │   │   │               │       │   │   ├── RegisterUserUseCase.java
│   │   │   │               │       │   │   └── AuthenticateUserUseCase.java
│   │   │   │               │       │   ├── document/
│   │   │   │               │       │   │   ├── UploadDocumentUseCase.java
│   │   │   │               │       │   │   ├── GetDocumentUseCase.java
│   │   │   │               │       │   │   └── DeleteDocumentUseCase.java
│   │   │   │               │       │   └── chat/
│   │   │   │               │       │       ├── AskQuestionUseCase.java
│   │   │   │               │       │       └── GetChatHistoryUseCase.java
│   │   │   │               │       │
│   │   │   │               │       └── outbound/                # Driven ports (SPI)
│   │   │   │               │           ├── persistence/
│   │   │   │               │           │   ├── UserRepository.java
│   │   │   │               │           │   ├── DocumentRepository.java
│   │   │   │               │           │   ├── DocumentChunkRepository.java
│   │   │   │               │           │   └── ChatRepository.java
│   │   │   │               │           ├── vector/
│   │   │   │               │           │   └── VectorStorePort.java
│   │   │   │               │           ├── ai/
│   │   │   │               │           │   ├── EmbeddingPort.java
│   │   │   │               │           │   └── LanguageModelPort.java
│   │   │   │               │           ├── storage/
│   │   │   │               │           │   └── FileStoragePort.java
│   │   │   │               │           └── audit/
│   │   │   │               │               └── AuditPort.java
│   │   │   │               │
│   │   │   │               ├── application/                     # APPLICATION LAYER
│   │   │   │               │   ├── service/
│   │   │   │               │   │   ├── user/
│   │   │   │               │   │   │   ├── UserService.java
│   │   │   │               │   │   │   └── AuthenticationService.java
│   │   │   │               │   │   ├── document/
│   │   │   │               │   │   │   ├── DocumentService.java
│   │   │   │               │   │   │   └── DocumentProcessingService.java
│   │   │   │               │   │   ├── chat/
│   │   │   │               │   │   │   └── ChatService.java
│   │   │   │               │   │   └── analytics/
│   │   │   │               │   │       └── AnalyticsService.java
│   │   │   │               │   │
│   │   │   │               │   └── dto/                         # Data Transfer Objects
│   │   │   │               │       ├── request/
│   │   │   │               │       │   ├── LoginRequest.java
│   │   │   │               │       │   ├── RegisterRequest.java
│   │   │   │               │       │   ├── DocumentUploadRequest.java
│   │   │   │               │       │   └── ChatRequest.java
│   │   │   │               │       └── response/
│   │   │   │               │           ├── AuthResponse.java
│   │   │   │               │           ├── DocumentResponse.java
│   │   │   │               │           ├── ChatResponse.java
│   │   │   │               │           ├── CitationResponse.java
│   │   │   │               │           └── ApiResponse.java
│   │   │   │               │
│   │   │   │               ├── adapter/                         # ADAPTERS LAYER (outermost)
│   │   │   │               │   ├── inbound/
│   │   │   │               │   │   └── rest/                    # REST Controllers
│   │   │   │               │   │       ├── AuthController.java
│   │   │   │               │   │       ├── DocumentController.java
│   │   │   │               │   │       ├── ChatController.java
│   │   │   │               │   │       ├── AdminController.java
│   │   │   │               │   │       └── AnalyticsController.java
│   │   │   │               │   │
│   │   │   │               │   └── outbound/
│   │   │   │               │       ├── persistence/             # JPA Adapters
│   │   │   │               │       │   ├── entity/              # JPA Entities
│   │   │   │               │       │   │   ├── UserEntity.java
│   │   │   │               │       │   │   ├── RoleEntity.java
│   │   │   │               │       │   │   ├── DocumentEntity.java
│   │   │   │               │       │   │   ├── DocumentChunkEntity.java
│   │   │   │               │       │   │   ├── ChatSessionEntity.java
│   │   │   │               │       │   │   ├── ChatMessageEntity.java
│   │   │   │               │       │   │   ├── FeedbackEntity.java
│   │   │   │               │       │   │   └── AuditLogEntity.java
│   │   │   │               │       │   ├── jpa/                 # Spring Data JPA Repositories
│   │   │   │               │       │   │   ├── UserJpaRepository.java
│   │   │   │               │       │   │   ├── RoleJpaRepository.java
│   │   │   │               │       │   │   ├── DocumentJpaRepository.java
│   │   │   │               │       │   │   ├── DocumentChunkJpaRepository.java
│   │   │   │               │       │   │   ├── ChatSessionJpaRepository.java
│   │   │   │               │       │   │   ├── ChatMessageJpaRepository.java
│   │   │   │               │       │   │   └── AuditLogJpaRepository.java
│   │   │   │               │       │   └── adapter/             # Port implementations
│   │   │   │               │       │       ├── UserPersistenceAdapter.java
│   │   │   │               │       │       ├── DocumentPersistenceAdapter.java
│   │   │   │               │       │       └── ChatPersistenceAdapter.java
│   │   │   │               │       ├── vector/
│   │   │   │               │       │   └── PgVectorAdapter.java
│   │   │   │               │       ├── ai/
│   │   │   │               │       │   ├── OpenAiEmbeddingAdapter.java
│   │   │   │               │       │   └── OpenAiLanguageModelAdapter.java
│   │   │   │               │       ├── storage/
│   │   │   │               │       │   └── LocalFileStorageAdapter.java
│   │   │   │               │       └── audit/
│   │   │   │               │           └── AuditLogAdapter.java
│   │   │   │               │
│   │   │   │               ├── infrastructure/                  # INFRASTRUCTURE (cross-cutting)
│   │   │   │               │   ├── config/
│   │   │   │               │   │   ├── SecurityConfig.java
│   │   │   │               │   │   ├── OpenApiConfig.java
│   │   │   │               │   │   ├── JpaConfig.java
│   │   │   │               │   │   ├── AsyncConfig.java
│   │   │   │               │   │   ├── CacheConfig.java
│   │   │   │               │   │   └── VectorStoreConfig.java
│   │   │   │               │   ├── security/
│   │   │   │               │   │   ├── jwt/
│   │   │   │               │   │   │   ├── JwtTokenProvider.java
│   │   │   │               │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │               │   │   │   └── JwtProperties.java
│   │   │   │               │   │   ├── UserDetailsServiceImpl.java
│   │   │   │               │   │   └── SecurityUtils.java
│   │   │   │               │   ├── exception/
│   │   │   │               │   │   ├── GlobalExceptionHandler.java
│   │   │   │               │   │   ├── BusinessException.java
│   │   │   │               │   │   ├── ResourceNotFoundException.java
│   │   │   │               │   │   ├── DocumentProcessingException.java
│   │   │   │               │   │   ├── StorageException.java
│   │   │   │               │   │   └── ErrorResponse.java
│   │   │   │               │   └── mapper/                      # MapStruct mappers
│   │   │   │               │       ├── UserMapper.java
│   │   │   │               │       ├── DocumentMapper.java
│   │   │   │               │       └── ChatMapper.java
│   │   │   │               │
│   │   │   │               └── shared/                          # Shared utilities
│   │   │   │                   ├── constants/
│   │   │   │                   │   ├── ApiConstants.java
│   │   │   │                   │   └── SecurityConstants.java
│   │   │   │                   ├── util/
│   │   │   │                   │   ├── FileUtils.java
│   │   │   │                   │   └── PaginationUtils.java
│   │   │   │                   └── validation/
│   │   │   │                       ├── AllowedFileType.java
│   │   │   │                       └── AllowedFileTypeValidator.java
│   │   │   │
│   │   │   └── resources/
│   │   │       ├── application.yml                              # Base config
│   │   │       ├── application-dev.yml                         # Dev profile
│   │   │       ├── application-prod.yml                        # Prod profile
│   │   │       ├── application-test.yml                        # Test profile
│   │   │       ├── db/
│   │   │       │   └── migration/                              # Flyway migrations
│   │   │       │       ├── V1__create_users_roles.sql
│   │   │       │       ├── V2__create_documents.sql
│   │   │       │       ├── V3__create_embeddings_chunks.sql
│   │   │       │       ├── V4__create_chat_history.sql
│   │   │       │       └── V5__create_audit_logs.sql
│   │   │       └── logback-spring.xml
│   │   │
│   │   └── test/
│   │       └── java/
│   │           └── com/
│   │               └── enterprise/
│   │                   └── knowledge/
│   │                       ├── architecture/
│   │                       │   └── ArchitectureTest.java        # ArchUnit tests
│   │                       ├── integration/
│   │                       │   └── BaseIntegrationTest.java
│   │                       └── unit/
│   │                           └── (unit tests per module)
│   │
│   ├── pom.xml
│   └── Dockerfile
│
├── frontend/                                                    # React (Sprint later)
│   └── ...
│
├── docker/
│   ├── postgres/
│   │   └── init/
│   │       └── 01-init-pgvector.sql
│   └── nginx/
│       └── nginx.conf
│
├── docs/
│   ├── architecture/
│   │   ├── architecture-diagram.md
│   │   ├── sequence-diagrams.md
│   │   └── er-diagram.md
│   └── api/
│       └── api-documentation.md
│
├── docker-compose.yml
├── docker-compose.dev.yml
├── .env.example
├── .gitignore
└── README.md
```