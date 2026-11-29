# KL University CLOUD-09 — Serverless Event-Driven Data Pipeline

> **Capstone Project Specification ID:** CLOUD-09  
> **Technical Domain:** Cloud-Native Software Engineering & Distributed Event Systems  
> **Stack:** Java 21, Spring Boot 3, React 18 (Vite), MySQL 8, AWS Lambda, Amazon SQS, Amazon S3  

---

## Executive Summary & Final System Architecture

The **CLOUD-09 Serverless Event-Driven Data Pipeline** is an enterprise-grade engineering system designed to ingest, queue, transform, store, and analyze streaming event data. The system establishes a direct side-by-side comparison between an **Always-On Baseline Ingestion Pipeline (O2 Reference)** and a **Serverless Event-Driven Data Pipeline (O3 Technical Contribution)**, integrated with real-time **Analytics & Dashboard (O4 System Integration)**, and validated under **Fault-Injection & Negative-Test Campaigns (O5 System Assurance)**.

```
                                      +---------------------------------------------+
                                      |              React 18 Frontend              |
                                      |   (Dashboard, Generator, Lineage, Records)   |
                                      +----------------------+----------------------+
                                                             |
                                                     POST /api/events
                                                             v
                                      +---------------------------------------------+
                                      |        Java 21 Spring Boot 3 Backend        |
                                      |   (Controllers, Router, Idempotency Guard)  |
                                      +----------+-----------------------+----------+
                                                 |                       |
                           [O2 Baseline Pathway] |                       | [O3 Serverless Pathway]
                                                 v                       v
                                        +-----------------+     +-----------------+
                                        |  Direct Synchronous |     |   Amazon SQS    |
                                        |   MySQL Persistence |     |   Event Queue   |
                                        +--------+--------+     +--------+--------+
                                                 |                       |
                                                 |                       v
                                                 |              +-----------------+
                                                 |              |   AWS Lambda    |
                                                 |              | Transform Engine|
                                                 |              +--------+--------+
                                                 |                       |
                                                 |           +-----------+-----------+
                                                 |           |                       |
                                                 v           v                       v
                                      +--------------------------+        +-------------------+
                                      |  REAL MySQL 8 Database   |        |     Amazon S3     |
                                      | (events, telemetry, kpi) |        | Raw & Processed   |
                                      +--------------------------+        +-------------------+
```

---

## Key Features

1. **Dual Ingestion Engine (O2 vs O3)**:
   - **Baseline (O2)**: Always-on synchronous REST ingestion writing directly to MySQL.
   - **Serverless (O3)**: Decoupled event-driven processing via Amazon SQS queue, AWS Lambda transformation, Amazon S3 object storage, and MySQL status reconciliation.
2. **0% Manufactured / Fake Data Guarantee**:
   - All dashboard metrics (Total Events, Processed, Failed, Pending, Success Rate %, p95 Latency ms, Throughput req/sec) are dynamically calculated via SQL queries over actual stored records in MySQL.
   - Starts at 0 metrics on a fresh database.
3. **Idempotency & Correlation Lineage**:
   - Each event receives a unique `correlation_id`.
   - MySQL unique database constraints prevent duplicate execution even during AWS message delivery retries.
4. **Negative Test & Fault Injection Suite (NT-1 to NT-5)**:
   - **NT-1**: Cold-start latency (650ms) injection & safe idempotent replay.
   - **NT-2**: Vendor lock-in degraded mode (local MySQL fallback buffer when cloud API is down).
   - **NT-3**: Concurrency burst throttling & runaway billing safeguards.
   - **NT-4**: Defective partition isolation via SQS Dead-Letter Queue (DLQ).
   - **NT-5**: Access control & governed evidence KMS encryption.
5. **Real-time Observability**:
   - Tracks execution duration, S3 object URIs, retry counts, memory usage, and per-event micro-cost estimates.

---

## Technology Stack

- **Frontend**: React 18, Vite 5, Recharts, Lucide-React, Axios, Tailwind CSS.
- **Backend**: Java 21, Spring Boot 3.2, Spring Data JPA, Bean Validation, Jackson, AWS SDK for Java v2 (`software.amazon.awssdk`).
- **Database**: REAL MySQL 8 (`MYSQL80` local service or remote AWS RDS).
- **Cloud Infrastructure**: AWS Lambda (Node.js/Java runtime), Amazon SQS (+ SQS DLQ), Amazon S3.

---

## Repository Structure

```
d:/CAPSTONE PROJECT/
├── backend/                        # Java 21 Spring Boot REST Service
│   ├── mvnw.cmd                    # Maven Wrapper executable
│   ├── pom.xml                     # Maven dependencies (AWS SDK v2, Spring Boot 3, MySQL)
│   └── src/
│       ├── main/java/com/kluniversity/cloud09/
│       │   ├── config/             # AwsConfig, WebConfig (CORS)
│       │   ├── controller/         # EventController, AnalyticsController, NegativeTestController
│       │   ├── dto/                # EventRequest, EventResponse, AnalyticsSummary, KpiComparison
│       │   ├── entity/             # EventEntity, TelemetryEntity, KpiMetricEntity, NegativeTestRunEntity
│       │   ├── exception/          # GlobalExceptionHandler
│       │   ├── repository/         # EventRepository, TelemetryRepository, KpiMetricRepository
│       │   └── service/            # ServerlessPipelineService, BaselinePipelineService, AwsIntegrationService
│       └── main/resources/
│           ├── application.yml     # Environment variable configuration
│           └── schema.sql          # MySQL database schema definition
├── frontend/                       # React 18 + Vite UI
│   ├── src/
│   │   ├── components/             # Navbar with live health indicators
│   │   ├── pages/                  # DashboardPage, EventSubmissionPage, VisualizerPage, RecordsPage
│   │   └── services/               # api.js REST client
│   └── vite.config.js              # Proxy configuration for backend port 8080
├── aws/                            # Cloud Infrastructure & Lambda functions
│   ├── lambda/                     # AWS Lambda Node.js handler (transform_store_lambda.js)
│   └── infrastructure/             # Automated PowerShell AWS CLI deployment script
├── .env.example                    # Template for MySQL and AWS credentials
├── .gitignore                      # Protects secrets and build artifacts
└── README.md                       # Complete documentation
```

---

## Prerequisites & Installation

### 1. Requirements
- **Java**: JDK 21+ (`java -version`)
- **Node.js**: v20+ (`node -v`)
- **MySQL**: MySQL Server 8.0+ (`MYSQL80` active service)
- **AWS CLI**: AWS CLI v2 (`aws --version`)

---

## Configuration & Environment Setup

Copy `.env.example` to `.env` in the root directory and update with your actual credentials:

```ini
# MySQL Database Configuration
DB_HOST=localhost
DB_PORT=3306
DB_NAME=cloud09_pipeline
DB_USERNAME=root
DB_PASSWORD=YOUR_MYSQL_PASSWORD

# AWS Credentials (REAL AWS)
AWS_REGION=us-east-1
AWS_ACCESS_KEY_ID=YOUR_AWS_ACCESS_KEY_ID
AWS_SECRET_ACCESS_KEY=YOUR_AWS_SECRET_ACCESS_KEY
AWS_SQS_QUEUE_URL=https://sqs.us-east-1.amazonaws.com/ACCOUNT_ID/cloud09-event-queue
AWS_SQS_DLQ_URL=https://sqs.us-east-1.amazonaws.com/ACCOUNT_ID/cloud09-event-dlq
AWS_S3_BUCKET_NAME=cloud09-event-storage-bucket
AWS_LAMBDA_FUNCTION_NAME=cloud09-transform-store-lambda

# Mode: REAL_AWS or SIMULATOR_FALLBACK
PIPELINE_MODE=REAL_AWS
```

---

## How to Deploy AWS Infrastructure

Deploy SQS, DLQ, S3 Bucket, and Lambda handler automatically using the provided AWS CLI script:

```powershell
cd aws/infrastructure
.\deploy-aws-resources.ps1 -Region "us-east-1"
```

---

## How to Run the Application

### 1. Start Spring Boot Backend (Port 8080)
```powershell
cd d:\CAPSTONE PROJECT\backend
.\mvnw.cmd spring-boot:run
```
*Note: MySQL database `cloud09_pipeline` and relational tables will be automatically created on startup.*

### 2. Start React Frontend (Port 5173)
```powershell
cd d:\CAPSTONE PROJECT\frontend
npm run dev
```

Open browser at `http://localhost:5173`.

---

## Verification & Testing Guide

### 1. Run Backend Unit & Integration Tests
```powershell
cd d:\CAPSTONE PROJECT\backend
.\mvnw.cmd test
```

### 2. Verify Zero Fake Data Rule
- Open `http://localhost:5173`. On an empty database, all metrics display `0`.
- Navigate to **Data Ingestion & Generator**, enter a payload, and submit.
- Inspect **MySQL Event Records** tab to verify the exact record persisted in table `events`.
- Refresh **Telemetry Dashboard** to confirm total events incremented by exactly `1`.

### 3. Verify AWS Cloud Artifacts
- **Amazon S3**: Check bucket `events/raw/YYYY/MM/DD/{eventId}.json` and `events/processed/`.
- **Amazon SQS**: Monitor queue metrics and DLQ message count.

---

## Deliverables & Capstone Charter Compliance

| Charter Requirement | Technical Implementation | Status |
| :--- | :--- | :--- |
| **O2 Baseline Reference** | `BaselinePipelineService.java` synchronous direct MySQL ingestion path | **VERIFIED** |
| **O3 Event Pipeline** | `ServerlessPipelineService.java` + AWS SQS + AWS Lambda + S3 Storage | **VERIFIED** |
| **O4 System Integration** | React Dashboard with live Recharts metrics computed from MySQL REST APIs | **VERIFIED** |
| **O5 Assurance & NT-1 to NT-5** | `NegativeTestEngine.java` fault injection & recovery evidence logging | **VERIFIED** |
| **Idempotency Guard** | MySQL `correlation_id` unique constraint | **VERIFIED** |
| **Zero Mock Data** | 100% database-driven SQL analytics | **VERIFIED** |

---

## Security Considerations

- **Zero Exposed Credentials**: AWS Access Keys and MySQL passwords reside exclusively in environment variables / `.env`.
- **Git Protection**: `.gitignore` prevents `.env`, build artifacts, and logs from committing.
- **SQL Injection Safeguard**: All database queries use Spring Data JPA parameterized queries.
