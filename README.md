# 🚀 ComplyVault Challenge

## 📖 Detailed Microservice Documentation

---

### **1. Ingestion & Validation Service**

**Purpose**
This service is the entry point of the system. It connects to external data sources (Slack, Email, etc.), receives incoming messages, and ensures they are valid before pushing them downstream.

**Core Responsibilities**

* Receive raw events/messages from external systems
* Validate them (schema correctness, required fields, duplicates)
* Publish validated events to Kafka for other services to consume

**Key Classes & Patterns**

* **MessageProcessingService** → Implements **Strategy Pattern** with multiple processors

  * Example: `DuplicateCheckProcessor`, `SchemaValidationProcessor`
  * ✅ *Why Strategy?* Each validation step can be swapped, extended, or re-ordered without changing the main service.

* **DuplicateCheckProcessor**

  * Checks if message ID already exists in DB/cache
  * *SRP (Single Responsibility Principle):* Does only duplicate detection

* **SchemaValidationProcessor**

  * Ensures message fields (sender, timestamp, content) exist
  * *OCP (Open/Closed Principle):* New validation rules can be added without altering this

* **Kafka Producer**

  * Implements **Observer Pattern** → other services subscribe by consuming from Kafka

**SOLID in Action**

* **S (SRP):** Each processor has one job
* **O (OCP):** Adding new validation = add new processor
* **D (DIP):** Depends on `MessageProcessor` interface, not concrete classes

---

### **2. Normalizer Service**

**Purpose**
Transforms validated raw messages into a **Canonical Message Schema**, ensuring downstream services deal with uniform, structured data.

**Core Responsibilities**

* Consume messages from Kafka
* Transform raw message → `CanonicalMessage`
* Enrich with metadata (tenant, timestamps, etc.)
* Persist to DB (MongoDB, Elasticsearch)
* Publish canonical events for Compliance & Search

**Key Classes & Patterns**

* **MessageService** → Orchestrates normalization using **Pipeline (Chain of Responsibility)**

  * ✅ *Why Pipeline?* Normalization has multiple steps → keeps them decoupled

* **MessageProcessingPipeline** → Processors chain:

  * `MappingProcessor`
  * `EnrichmentProcessor`
  * `StorageProcessor`

* **CanonicalMessage (Model)** → Built with **Builder Pattern (via Lombok)**

  * ✅ *Why Builder?* Many optional fields (headers, attachments, tenant info)

* **ElasticStorageService** → Uses **Repository Pattern** to abstract Elasticsearch

**SOLID in Action**

* **S:** Each pipeline stage = one concern
* **O:** Add new processors without modifying pipeline
* **I (ISP):** Each processor interface is small/focused
* **D:** Depends on abstractions, not DB-specific classes

---

### **3. Compliance Service**

**Purpose**
Applies business & regulatory policies to canonical messages. Ensures compliance with retention laws, keyword monitoring, etc. Sends alerts if violations occur.

**Core Responsibilities**

* Consume canonical messages from Kafka
* Apply policies (retention, keyword blocking, sensitive data checks)
* Send notifications via Slack, Email, or AWS SNS
* Store audit trail for investigations

**Key Classes & Patterns**

* **PolicyEngine** → Uses **Strategy Pattern**

  * Each policy = strategy (`RetentionPolicy`, `KeywordPolicy`, `PIIDataPolicy`)
  * ✅ *Why Strategy?* Add/remove policies easily

* **NotificationService** → Uses **Factory Pattern**

  * Chooses notification channel (Slack, Email, SNS)
  * ✅ *Why Factory?* Keeps compliance logic clean

* **AuditService** → Logs all compliance decisions

  * Implements **Observer Pattern**

**SOLID in Action**

* **S:** Policies check compliance; Notifications send alerts
* **O:** Add new policy without editing PolicyEngine
* **L (Liskov):** All policies implement `Policy` interface
* **D:** Depends on abstractions, not concrete implementations

---

### 🔄 **End-to-End Flow**

1. Message enters **Ingestion Service**

   * Validation pipeline → Validated message → Kafka

2. **Normalizer Service** consumes

   * Runs pipeline → Builds CanonicalMessage → Stores in DBs → Publishes event

3. **Compliance Service** consumes

   * PolicyEngine applies checks → If violation → Notification + Audit log

✅ Loosely coupled, extensible, SOLID principles applied

---

### 🐳 Docker Setup (Per Service)

**Generic Dockerfile**

```dockerfile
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
```

**Build Images**

```bash
docker build -t ingestion-service ./IngestionAndValidation
docker build -t normalizer-service ./normalizer
docker build -t compliance-service ./compliance
```

**Run Containers**

```bash
docker run -p 8080:8080 ingestion-service
docker run -p 8081:8080 normalizer-service
docker run -p 8082:8080 compliance-service
```

---

### 🏗️ System Architecture

```
%% =================== Clients ===================
User([🧑 User / Angular UI]) --> Ingress[🌐 Ingress Controller (NGINX)]

%% =================== Microservices ===================
subgraph Microservices["⚙️ Microservices Layer"]
    Raw[📥 Raw Storage Service]
    Normalizer[🔄 Normalizer Service]
    Compliance[✅ Compliance Service]
    Audit[📝 Audit Service]
end

Ingress --> Raw
Raw -->|Duplicate| Audit
Raw -->|Unique| S3[(☁️ AWS S3 Immutable Storage)]
Raw --> Normalizer
Normalizer --> ES[(🔍 Elasticsearch)]
Normalizer --> Canonical[(📦 Kafka Canonical Events)]
Canonical --> Compliance
Compliance --> Postgres[(🗄️ Postgres - Policy Hits)]
Compliance --> Notify[📢 Notification Service (Slack/Email/SNS)]
Audit --> AuditDB[(🗃️ MongoDB - Logs)]

%% =================== UI Layer ===================
User -->|Search| ES
User -->|Review Policies| Postgres
User -->|View Logs| AuditDB

%% =================== Deployment ===================
subgraph Deployment["☸️ Deployment"]
    Docker[🐳 Docker Images] --> K8s[📦 Kubernetes Pods]
    K8s --> Istio[🔗 Service Mesh (Istio/Linkerd)]
    Istio --> Ingress
end

%% =================== Observability ===================
subgraph Observability["📊 Observability"]
    Metrics[📈 Metrics → Prometheus → Grafana]
end

%% Metrics Flow
Raw -.-> Metrics
Normalizer -.-> Metrics
Compliance -.-> Metrics

```

---


