# Birth Registration Service

A DIGIT-compliant microservice for managing birth registration applications. Built as part of DIGIT Certification program.

## Table of Contents
- [Overview](#overview)
- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [Setup & Installation](#setup--installation)
- [Configuration](#configuration)
- [API Documentation](#api-documentation)
- [Sample Payloads](#sample-payloads)
- [Workflow](#workflow)
- [Testing](#testing)
- [Troubleshooting](#troubleshooting)

---

## Overview

This service provides REST APIs for:
- **Creating** birth registration applications
- **Searching** existing applications
- **Updating** applications (workflow state transitions)

### Key Features
- Integration with DIGIT User Service for parent (father/mother) management
- Integration with DIGIT Workflow Service for application state management
- Integration with DIGIT IDGen Service for application number generation
- Kafka-based async persistence via Persister Service
- SMS notifications on application creation(event pushed into kafka, but no notification is sent as it's not connected to external SMS service of DIGIT)

---

## Architecture

```
┌─────────────────────────────────────────────────────────────────────────┐
│                        Birth Registration Service                        │
├─────────────────────────────────────────────────────────────────────────┤
│  Controller Layer                                                        │
│  └── BirthApiController (REST endpoints)                                │
├─────────────────────────────────────────────────────────────────────────┤
│  Service Layer                                                           │
│  ├── BirthRegistrationService (Core business logic)                     │
│  ├── UserService (User management)                                      │
│  ├── WorkflowService (State transitions)                                │
│  └── NotificationService (SMS notifications)                            │
├─────────────────────────────────────────────────────────────────────────┤
│  Data Layer                                                              │
│  ├── BirthRegistrationRepository (Database queries)                     │
│  ├── BirthApplicationQueryBuilder (SQL query construction)              │
│  └── BirthApplicationRowMapper (Result set mapping)                     │
├─────────────────────────────────────────────────────────────────────────┤
│  Support Components                                                      │
│  ├── BirthApplicationEnrichment (Data enrichment)                       │
│  ├── BirthApplicationValidator (Validation)                             │
│  └── Kafka Producer/Consumer (Async messaging)                          │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│          External DIGIT Services(connected by port-forwarding)          │
├──────────────┬──────────────┬──────────────┬──────────────┬─────────────┤
│ User Service │ IDGen Service│ Workflow Svc │ Persister Svc│ Kafka       │
│ (Port 8091)  │ (Port 8093)  │ (Port 8094)  │ (YAML config)│ (Port 9092) │
└──────────────┴──────────────┴──────────────┴──────────────┴─────────────┘
```

### Data Flow

```
1. CREATE Flow:
   Request → Validate → Enrich (UUID, AppNo) → Create Users → Init Workflow → Kafka → Persister → DB

2. SEARCH Flow:
   Request → Query DB → Enrich User Details → Response

3. UPDATE Flow:
   Request → Validate Exists → Update Audit → Transition Workflow → Kafka → Persister → DB
```

---

## Prerequisites

- **Java 17+**
- **Maven 3.6+**
- **PostgreSQL 14+**
- **Kafka** (running on localhost:9092)
- **DIGIT Services** (port-forwarded or running locally):
  - User Service (8091)
  - IDGen Service (8093)
  - Workflow Service (8094)
  - Persister Service

---

## Setup & Installation

### 1. Clone and Build
```bash
cd birth-registration
mvn clean install
```

### 2. Database Setup
```bash
# Connect to PostgreSQL
psql -U postgres -d postgres -h localhost

# Tables are auto-created by Flyway migration
# If needed, manually clean:
DROP TABLE IF EXISTS flyway_schema_history CASCADE;
DROP TABLE IF EXISTS eg_bt_registration CASCADE;
DROP TABLE IF EXISTS eg_bt_address CASCADE;
```

### 3. Port Forward DIGIT Services (if using remote dev environment)
```bash
# User Service
kubectl port-forward <egov-user> 8091:8080 -n egov

# IDGen Service
kubectl port-forward <egov-idgen> 8093:8080 -n egov

# Workflow Service
kubectl port-forward <egov-workflow-v2> 8094:8080 -n egov
```

### 4. Start the Application
```bash
mvn spring-boot:run
```

Application runs on: `http://localhost:8080`

---

## Configuration

Key properties in `application.properties`:

```properties
# Server
server.port=8080
server.context-path=/birth-registration

# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=postgres

# Kafka
kafka.config.bootstrap_server_config=localhost:9092

# DIGIT Services
egov.user.host=http://localhost:8091
egov.idgen.host=http://localhost:8093
egov.workflow.host=http://localhost:8094

# Kafka Topics
btr.kafka.create.topic=save-bt-application
btr.kafka.update.topic=update-bt-application
```

---

## API Documentation

### Base URL
```
http://localhost:8080/birth-registration
```

### Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/registration/v1/_create` | Create new birth registration |
| POST | `/v1/registration/_search` | Search birth registrations |
| POST | `/registration/v1/_update` | Update birth registration (workflow) |

### Swagger UI
Access Swagger documentation at:
```
http://localhost:8080/swagger-ui/index.html
```

---

## Sample Payloads

### 1. Create Birth Registration

**Endpoint:** `POST /birth-registration/registration/v1/_create`

**Important:** The `userInfo` in `RequestInfo` must contain a valid user UUID that exists in the User Service.

```json
{
  "RequestInfo": {
    "apiId": "Rainmaker",
    "action": "",
    "did": 1,
    "key": "",
    "msgId": "20170310130900|en_IN",
    "requesterId": "",
    "ts": 1513579888683,
    "ver": ".01",
    "authToken": "c04e92af-a354-4628-995b-d53076111a16",
    "userInfo": {
      "id": 24226,
      "uuid": "f676b1a9-cb5e-43ef-a899-897e439b7328",
      "userName": "HRUTHVIK",
      "name": "HRUTHVIK User",
      "mobileNumber": "9876543210",
      "emailId": "test@example.com",
      "roles": [
        {
          "id": 1,
          "name": "CITIZEN",
          "code": "CITIZEN",
          "tenantId": "dev"
        }
      ],
      "tenantId": "dev",
      "type": "CITIZEN",
      "active": true
    }
  },
  "BirthRegistrationApplications": [
    {
      "tenantId": "dev",
      "babyFirstName": "Aarav",
      "babyLastName": "Kumar",
      "placeOfBirth": "Civil Hospital, Chandigarh",
      "timeOfBirth": 1200,
      "doctorName": "Dr. Sharma",
      "hospitalName": "Civil Hospital",
      "father": {
        "userName": "father_user",
        "name": "Rajesh Kumar",
        "mobileNumber": "9876543210",
        "emailId": "father@example.com",
        "tenantId": "dev",
        "type": "CITIZEN",
        "roles": [
          {
            "id": 1,
            "name": "CITIZEN",
            "code": "CITIZEN",
            "tenantId": "dev"
          }
        ]
      },
      "mother": {
        "userName": "mother_user",
        "name": "Priya Kumar",
        "mobileNumber": "9876543211",
        "emailId": "mother@example.com",
        "tenantId": "dev",
        "type": "CITIZEN",
        "roles": [
          {
            "id": 1,
            "name": "CITIZEN",
            "code": "CITIZEN",
            "tenantId": "dev"
          }
        ]
      },
      "address": {
        "tenantId": "dev",
        "applicantAddress": {
          "tenantId": "dev",
          "address": "123 Main Street",
          "city": "Chandigarh",
          "pinCode": "160001"
        }
      },
      "workflow": {
        "action": "APPLY",
        "comments": "New birth registration application"
      }
    }
  ]
}
```

**cURL:**
```bash
curl -X POST "http://localhost:8080/birth-registration/registration/v1/_create" \
  -H "Content-Type: application/json" \
  -d @create-request.json
```

---

### 2. Search Birth Registration

**Endpoint:** `POST /birth-registration/v1/registration/_search`

```json
{
  "RequestInfo": {
    "apiId": "Rainmaker",
    "action": "",
    "did": 1,
    "key": "",
    "msgId": "20170310130900|en_IN",
    "ts": 1513579888683,
    "ver": ".01",
    "authToken": "c04e92af-a354-4628-995b-d53076111a16",
    "userInfo": {
      "id": 24226,
      "uuid": "f676b1a9-cb5e-43ef-a899-897e439b7328",
      "userName": "HRUTHVIK",
      "name": "HRUTHVIK User",
      "tenantId": "dev",
      "type": "CITIZEN"
    }
  },
  "BirthApplicationSearchCriteria": {
    "tenantId": "dev",
    "applicationNumber": "BTR-2026-000001"
  }
}
```

**cURL:**
```bash
curl -X POST "http://localhost:8080/birth-registration/v1/registration/_search" \
  -H "Content-Type: application/json" \
  -d @search-request.json
```

---

### 3. Update Birth Registration (Approve)

**Endpoint:** `POST /birth-registration/registration/v1/_update`

```json
{
  "RequestInfo": {
    "apiId": "Rainmaker",
    "action": "",
    "did": 1,
    "key": "",
    "msgId": "20170310130900|en_IN",
    "ts": 1513579888683,
    "ver": ".01",
    "authToken": "c04e92af-a354-4628-995b-d53076111a16",
    "userInfo": {
      "id": 24226,
      "uuid": "f676b1a9-cb5e-43ef-a899-897e439b7328",
      "userName": "HRUTHVIK",
      "name": "HRUTHVIK User",
      "tenantId": "dev",
      "type": "EMPLOYEE",
      "roles": [
        {
          "id": 2,
          "name": "EMPLOYEE",
          "code": "EMPLOYEE",
          "tenantId": "dev"
        }
      ]
    }
  },
  "BirthRegistrationApplications": [
    {
      "applicationNumber": "BTR-2026-000001",
      "tenantId": "dev",
      "workflow": {
        "action": "APPROVE",
        "comments": "Application approved after verification"
      }
    }
  ]
}
```

**cURL:**
```bash
curl -X POST "http://localhost:8080/birth-registration/registration/v1/_update" \
  -H "Content-Type: application/json" \
  -d @approve-request.json
```

---

### 4. Update Birth Registration (Reject)

**Endpoint:** `POST /birth-registration/registration/v1/_update`

```json
{
  "RequestInfo": {
    "apiId": "Rainmaker",
    "action": "",
    "did": 1,
    "key": "",
    "msgId": "20170310130900|en_IN",
    "ts": 1513579888683,
    "ver": ".01",
    "authToken": "c04e92af-a354-4628-995b-d53076111a16",
    "userInfo": {
      "id": 24226,
      "uuid": "f676b1a9-cb5e-43ef-a899-897e439b7328",
      "userName": "HRUTHVIK",
      "name": "HRUTHVIK User",
      "tenantId": "dev",
      "type": "EMPLOYEE",
      "roles": [
        {
          "id": 2,
          "name": "EMPLOYEE",
          "code": "EMPLOYEE",
          "tenantId": "dev"
        }
      ]
    }
  },
  "BirthRegistrationApplications": [
    {
      "applicationNumber": "BTR-2026-000001",
      "tenantId": "dev",
      "workflow": {
        "action": "REJECT",
        "comments": "Application rejected - incomplete documents"
      }
    }
  ]
}
```

**cURL:**
```bash
curl -X POST "http://localhost:8080/birth-registration/registration/v1/_update" \
  -H "Content-Type: application/json" \
  -d @sample-requests/reject-request.json
```

---

### 5. Update Birth Registration (Pay - Complete Registration)

**Endpoint:** `POST /birth-registration/registration/v1/_update`

After approval, the application can be marked as complete by processing payment:

```json
{
  "RequestInfo": {
    "apiId": "Rainmaker",
    "action": "",
    "did": 1,
    "key": "",
    "msgId": "20170310130900|en_IN",
    "ts": 1513579888683,
    "ver": ".01",
    "authToken": "c04e92af-a354-4628-995b-d53076111a16",
    "userInfo": {
      "id": 24226,
      "uuid": "f676b1a9-cb5e-43ef-a899-897e439b7328",
      "userName": "HRUTHVIK",
      "name": "HRUTHVIK User",
      "tenantId": "dev",
      "type": "CITIZEN",
      "roles": [
        {
          "id": 1,
          "name": "CITIZEN",
          "code": "CITIZEN",
          "tenantId": "dev"
        }
      ]
    }
  },
  "BirthRegistrationApplications": [
    {
      "applicationNumber": "BTR-2026-000001",
      "tenantId": "dev",
      "workflow": {
        "action": "PAY",
        "comments": "Payment completed for birth registration"
      }
    }
  ]
}
```

**cURL:**
```bash
curl -X POST "http://localhost:8080/birth-registration/registration/v1/_update" \
  -H "Content-Type: application/json" \
  -d @sample-requests/pay-request.json
```

---

## Workflow

### BTR Workflow States

```
┌────────┐     APPLY      ┌─────────┐
│  null  │───────────────▶│ APPLIED │
└────────┘                └────┬────┘
                               │
                  ┌────────────┼────────────┐
                  │            │            │
               APPROVE      REJECT        PAY
                  │            │            │
                  ▼            ▼            ▼
            ┌──────────┐ ┌──────────┐ ┌──────────────────┐
            │ APPROVED │ │ REJECTED │ │REGISTRATIONCOMPLETED│
            └──────────┘ └──────────┘ └──────────────────┘
```

### Workflow Actions

| Current State | Action | Next State | Allowed Roles |
|---------------|--------|------------|---------------|
| null (Start) | APPLY | APPLIED | CITIZEN, EMPLOYEE |
| APPLIED | APPROVE | APPROVED | EMPLOYEE, BTR_APPROVER |
| APPLIED | REJECT | REJECTED | EMPLOYEE, BTR_APPROVER |
| APPROVED | PAY | REGISTRATIONCOMPLETED | SYSTEM_PAYMENT, CITIZEN, EMPLOYEE |
| REJECTED | - | - | Terminal State |
| REGISTRATIONCOMPLETED | - | - | Terminal State |

### Workflow Configuration

The BTR workflow must be configured in the Workflow Service. POST this configuration to the Workflow Service:

**Endpoint:** `POST /egov-workflow-v2/egov-wf/businessservice/_create`

See `sample-requests/workflow-config.json` for the complete configuration. Key points:

- **Start State:** null (initial state)
- **APPLY Action:** Transitions from null → APPLIED (allowed for CITIZEN, EMPLOYEE)
- **APPROVE Action:** Transitions from APPLIED → APPROVED (allowed for EMPLOYEE, BTR_APPROVER)
- **REJECT Action:** Transitions from APPLIED → REJECTED (allowed for EMPLOYEE, BTR_APPROVER)
- **PAY Action:** Transitions from APPROVED → REGISTRATIONCOMPLETED (allowed for SYSTEM_PAYMENT, CITIZEN, EMPLOYEE)
- **Terminal States:** REJECTED, REGISTRATIONCOMPLETED (no further actions)

**cURL to configure workflow:**
```bash
curl -X POST "http://localhost:8094/egov-workflow-v2/egov-wf/businessservice/_create" \
  -H "Content-Type: application/json" \
  -d @sample-requests/workflow-config.json
```

---

## Testing

### Complete Workflow Test Sequence

Follow these steps to test the entire birth registration workflow:

#### Step 1: Configure Workflow
```bash
curl -X POST "http://localhost:8094/egov-workflow-v2/egov-wf/businessservice/_create" \
  -H "Content-Type: application/json" \
  -d @sample-requests/workflow-config.json
```

#### Step 2: Create Application (APPLY action)
```bash
curl -X POST "http://localhost:8080/birth-registration/registration/v1/_create" \
  -H "Content-Type: application/json" \
  -d @sample-requests/create-request.json
```
**Expected Response:** Application created with status `APPLIED`

#### Step 3: Search Application
```bash
curl -X POST "http://localhost:8080/birth-registration/v1/registration/_search" \
  -H "Content-Type: application/json" \
  -d @sample-requests/search-request.json
```
**Expected Response:** Application details with status `APPLIED`

#### Step 4: Approve Application (APPROVE action)
```bash
curl -X POST "http://localhost:8080/birth-registration/registration/v1/_update" \
  -H "Content-Type: application/json" \
  -d @sample-requests/approve-request.json
```
**Expected Response:** Application updated with status `APPROVED`

#### Step 5: Complete Registration (PAY action)
```bash
curl -X POST "http://localhost:8080/birth-registration/registration/v1/_update" \
  -H "Content-Type: application/json" \
  -d @sample-requests/pay-request.json
```
**Expected Response:** Application updated with status `REGISTRATIONCOMPLETED`

#### Alternative: Reject Application (REJECT action)
Instead of approving, you can reject at step 4:
```bash
curl -X POST "http://localhost:8080/birth-registration/registration/v1/_update" \
  -H "Content-Type: application/json" \
  -d @sample-requests/reject-request.json
```
**Expected Response:** Application updated with status `REJECTED` (terminal state)

### Verify in Database
```sql
-- Check birth registration records
SELECT id, application_number, status FROM eg_bt_registration;

-- Check address records
SELECT id, address FROM eg_bt_address;

---

## Project Structure

```
birth-registration/
├── src/main/java/digit/
│   ├── config/                 # Configuration classes
│   │   ├── BTRConfiguration.java
│   │   ├── Configuration.java
│   │   ├── MainConfiguration.java
│   │   └── ServiceConstants.java
│   ├── enrichment/             # Data enrichment
│   │   └── BirthApplicationEnrichment.java
│   ├── kafka/                  # Kafka producers/consumers
│   │   ├── Producer.java
│   │   ├── Consumer.java
│   │   └── NotificationConsumer.java
│   ├── repository/             # Data access layer
│   │   ├── BirthRegistrationRepository.java
│   │   ├── ServiceRequestRepository.java
│   │   ├── querybuilder/
│   │   └── rowmapper/
│   ├── service/                # Business logic
│   │   ├── BirthRegistrationService.java
│   │   ├── UserService.java
│   │   ├── WorkflowService.java
│   │   └── NotificationService.java
│   ├── util/                   # Utility classes
│   │   ├── IdgenUtil.java
│   │   ├── UserUtil.java
│   │   └── ResponseInfoFactory.java
│   ├── validators/             # Validation logic
│   │   └── BirthApplicationValidator.java
│   └── web/
│       ├── controllers/        # REST controllers
│       │   └── BirthApiController.java
│       └── models/             # Request/Response models
├── src/main/resources/
│   ├── application.properties
│   └── db/migration/main/      # Flyway migrations
├── sample-requests/            # Sample JSON payloads
├── pom.xml
└── README.md
```
---