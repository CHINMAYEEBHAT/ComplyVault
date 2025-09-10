#### **ComplyVault Challenge**

📖 Detailed Microservice Documentation
1. IngestionAndValidation Service
   Purpose:

This service is the entry point of the system. It connects to different external data sources (Slack, Email, etc.), receives incoming messages, and ensures they are valid before pushing them downstream.
Core Responsibilities
Receive raw events/messages from external systems.
Validate them (schema correctness, required fields, duplicates).
Publish validated events to Kafka for other services to consume.
Key Classes & Patterns
MessageProcessingService
Implements a Strategy Pattern with multiple processors.
Example: DuplicateCheckProcessor, SchemaValidationProcessor.
✅ Why Strategy? Because each validation step can be swapped, extended, or re-ordered without changing the main service.
DuplicateCheckProcessor
Checks if message ID already exists in DB/cache.
SRP (Single Responsibility): Does only duplicate detection.
SchemaValidationProcessor
Ensures message fields (sender, timestamp, content) exist.
OCP (Open/Closed): New validation rules can be added without altering this.
Kafka Producer
Implements Observer Pattern: other services “subscribe” to these events by consuming from Kafka.
SOLID in Action
S (SRP): Each processor has one job.
O (OCP): Adding a new validation means adding a new processor, not changing core code.
D (DIP): The service depends on the MessageProcessor interface, not concrete classes.
2. Normalizer Service
   Purpose:

Transforms validated raw messages into a Canonical Message Schema. This ensures all downstream services deal with uniform, structured data.
Core Responsibilities
Consume messages from Kafka.
Transform raw message → CanonicalMessage.
Enrich message with metadata (tenant, timestamps, etc.).
Persist to DB (MongoDB, Elasticsearch).
Publish canonical events for Compliance and Search.
Key Classes & Patterns
MessageService
Orchestrates the normalization.
Uses Pipeline (Chain of Responsibility) pattern.
✅ Why? Normalization has multiple steps (parsing → mapping → enrichment → save). Pipeline keeps them decoupled.
MessageProcessingPipeline
Chain of processors: MappingProcessor, EnrichmentProcessor, StorageProcessor.
CanonicalMessage (Model)
Built with Builder Pattern (via Lombok).
✅ Why Builder? CanonicalMessage has many optional fields (headers, attachments, tenant info).
ElasticStorageService
Uses Repository Pattern to abstract Elasticsearch operations.
✅ Why? Keeps persistence logic separate from business logic.
SOLID in Action
S: Each pipeline stage handles one concern.
O: Add new processors without modifying the pipeline class.
I (ISP): Each processor interface is small and focused.
D: Depends on abstractions like MessageProcessor, not on Mongo/Elastic classes directly.
3. Compliance Service
   Purpose:

Applies business and regulatory policies to canonical messages. Ensures compliance with retention laws, keyword monitoring, etc. Sends alerts if violations are found.
Core Responsibilities
Consume canonical messages from Kafka.
Apply policies (retention, keyword blocking, sensitive data checks).
If violation → send notification via Slack, Email, or AWS SNS.
Store audit trail for investigations.
Key Classes & Patterns
PolicyEngine
Uses Strategy Pattern.
Each policy is implemented as a strategy: RetentionPolicy, KeywordPolicy, PIIDataPolicy.
✅ Why Strategy? Easy to add/remove policies without touching the engine.
NotificationService
Uses Factory Pattern to decide notification channel (Slack, Email, SNS).
✅ Why Factory? Avoids cluttering Compliance logic with channel-specific details.
AuditService
Logs all compliance decisions (SUCCESS/FAILURE).
Implements Observer Pattern (audit subscribers get notified whenever compliance check happens).
SOLID in Action
S: Policies only check compliance, Notifications only send alerts.
O: Add new policy without editing PolicyEngine.
L (Liskov): All policies implement Policy interface and can replace each other.
D: Depends on Policy and Notifier abstractions, not concrete implementations.
🔄 End-to-End Flow
Message enters Ingestion Service
Validation pipeline runs → validated message → Kafka.
Normalizer consumes message
Runs pipeline → CanonicalMessage built → stores in DBs → publishes canonical event.
Compliance consumes canonical event
PolicyEngine applies strategies → violation? → Notification + Audit log.
This way, the system is loosely coupled, extensible, and follows DDD-lite boundaries.
🐳 Docker Setup (per service)
Each service gets a similar Dockerfile:
# ---------- Build Stage ----------
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests
# ---------- Run Stage ----------
FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
Build images:
docker build -t ingestion-service ./IngestionAndValidation
docker build -t normalizer-service ./normalizer
docker build -t compliance-service ./compliance
Run containers:
docker run -p 8080:8080 ingestion-service
docker run -p 8081:8080 normalizer-service
docker run -p 8082:8080 compliance-service



┌─────────────────────────────┐
│     User (Postman Client)   │
│  Send JSON via REST API     │
└───────────────┬─────────────┘
                │
                ▼
┌─────────────────────────────┐
│   Raw Storage Microservice  │
│  - Receives REST API input  │
│  - Validates JSON schema    │
│  - Deduplication check      │
│  - Access Control:          │
│    * One user → Read/Write  │
│    * Others → Read Only     │
│  - Stores unique raw data   │
│    in AWS S3 (via IAM role) │
└─────────────────────────────┘
    │ duplicate             │ new
    ▼                       ▼
┌─────────────────┐   ┌──────────────────────────────┐
│ Audit Service   │   │ AWS S3 (Immutable storage)   │
│ (Log duplicate) │   │   (accessed only via Raw Svc)│
└─────────────────┘   └───────────────┬──────────────┘
                                      │
                                      ▼
                     ┌───────────────────────────────┐
                     │ Normalization Microservice    │
                     │ - Fetches raw via Raw Svc API │
                     │ - Converts to Canonical Schema│
                     │ - Index documents in Elastic  │
                     └───────────────┬───────────────┘
                                     │
                                     ▼
                     ┌───────────────────────────────┐
                     │ Audit Microservice            │
                     │ - Stores all activity logs    │
                     │ - MongoDB backend             │
                     └───────────────┬───────────────┘
                                     │
                                     ▼
                     ┌───────────────────────────────┐
                     │ Compliance Policy Microservice│
                     │ - Runs compliance checks      │
                     │ - Stores flagged msgs in PG   │
                     │   (Msg ID, Policy ID, Status) │
                     └───────────────┬───────────────┘
                                     │
                                     ▼
                     ┌───────────────────────────────┐
                     │ Angular UI Layer              │
                     │                               │
                     │ - Full-text & field search    │
                     │   (Elastic)                   │
                     │ - Policy Hits Review (PG)     │
                     │ - Audit Log Viewer (MongoDB)  │
                     └───────────────────────────────┘

┌──────────────────────────────────────────────────────────────┐
│ Diagnostics (All Microservices):                             │
│  → Local Disk Logs for debugging & monitoring                │
└──────────────────────────────────────────────────────────────┘
