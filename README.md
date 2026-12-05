# Mutual Fund SIP & NAV Allocation Engine

A Spring Boot backend system that manages mutual funds, daily NAV records, investor SIP mandates, automated SIP execution, and NAV-based unit allocation.

The project demonstrates backend engineering concepts relevant to FinTech systems, including financial precision, scheduled processing, relational data modeling, REST API design, database integrity, automated testing, Docker containerization, and performance analysis.

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Spring%20Boot-Backend-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/PostgreSQL-Database-4169E1?logo=postgresql&logoColor=white" alt="PostgreSQL"/>
  <img src="https://img.shields.io/badge/Docker-Containerized-2496ED?logo=docker&logoColor=white" alt="Docker"/>
  <img src="https://img.shields.io/badge/Maven-Build-C71A36?logo=apachemaven&logoColor=white" alt="Maven"/>
  <img src="https://img.shields.io/badge/JUnit-Testing-25A162?logo=junit5&logoColor=white" alt="JUnit 5"/>
  <img src="https://img.shields.io/badge/Apache%20JMeter-Performance-D22128?logo=apachejmeter&logoColor=white" alt="Apache JMeter"/>
</p>

<p align="center">
  <img src="https://skillicons.dev/icons?i=java,spring,postgres,docker,maven,git,github" alt="Technology Stack"/>
</p>

---

## 🔗 Project Links

- **GitHub Repository:** [SIP Allocation Engine](https://github.com/AnuragNikumbh13/sip-allocation-engine)
- **Swagger UI:** http://localhost:8080/swagger-ui/index.html
- **OpenAPI Documentation:** http://localhost:8080/v3/api-docs

---

## 🚀 Key Features

- Mutual fund management
- Daily NAV management
- Investor SIP management
- Automated scheduled SIP execution
- NAV-based unit allocation
- Financial calculations using `BigDecimal`
- Database-enforced idempotency
- PostgreSQL persistence
- Global exception handling
- DTO-based REST APIs
- OpenAPI documentation with Swagger UI
- Automated testing using JUnit and Mockito
- Dockerized Spring Boot application
- Docker Compose orchestration
- Persistent PostgreSQL storage
- Apache JMeter performance testing
- Dataset-scale scalability analysis

---

## 🏗️ Application Architecture

The application follows a layered Spring Boot architecture.

```text
Client
  |
  v
Controller Layer
  |
  v
Service Layer
  |
  v
Repository Layer
  |
  v
PostgreSQL Database
```

Scheduled SIP processing:

```text
Spring Scheduler
      |
      v
Find Due SIPs
      |
      v
Retrieve NAV
      |
      v
Calculate Units
      |
      v
Check Idempotency
      |
      v
Create Allocation Record
      |
      v
PostgreSQL
```

### Domain Model

```text
Fund
 |
 +---- FundNAV
 |
 +---- InvestorSIP
          |
          +---- SIPAllocationRecord
```

| Entity | Responsibility |
|---|---|
| `Fund` | Stores mutual fund information |
| `FundNAV` | Stores daily NAV records |
| `InvestorSIP` | Stores investor SIP mandates |
| `SIPAllocationRecord` | Stores completed SIP allocations |

### Database Integrity

The application uses PostgreSQL constraints to protect important business rules.

| Constraint | Purpose |
|---|---|
| UNIQUE fund symbol | Prevents duplicate funds |
| UNIQUE (fund_id, nav_date) | Prevents duplicate NAV records for a fund and date |
| UNIQUE (sip_id, allocation_date) | Prevents duplicate allocations for a SIP and date |

---

## 💰 SIP Allocation Logic

The system calculates mutual fund units using:

\[
\text{Units Allocated} = \frac{\text{SIP Amount}}{\text{NAV}}
\]

Financial calculations use Java `BigDecimal` with:

- Scale: 4
- Rounding: `RoundingMode.HALF_UP`

Example:

```text
SIP Amount = ₹5,000
NAV        = ₹125.75

Units = 5000 / 125.75

       = 39.761431...

Final Units = 39.7614
```

Using `BigDecimal` avoids the floating-point precision issues associated with `double` and `float` in financial calculations.

---

## ⏰ Scheduled SIP Execution

The application uses Spring Scheduling to process SIP mandates.

Current development configuration:

```java
@Scheduled(cron = "0 * * * * *")
```

The scheduler runs every minute for demonstration purposes.

It processes only active SIPs whose `deductionDay` matches the current day of the month.

### Execution Process

1. Retrieve the current date.
2. Find active SIPs due on the current day.
3. Check whether an allocation already exists.
4. Retrieve the NAV for the relevant fund and execution date.
5. Calculate the units using `BigDecimal`.
6. Round the result to four decimal places.
7. Create and persist the `SIPAllocationRecord`.

If NAV is missing or invalid, the SIP is skipped.

### Idempotency

The application implements idempotency at two levels.

**Application Level**

Before creating an allocation, the repository checks whether an allocation already exists for the same SIP and date.

```java
findBySipAndAllocationDate(sip, today)
```

If the record exists, processing is skipped.

**Database Level**

A unique constraint protects the same business rule:

```sql
UNIQUE(sip_id, allocation_date)
```

This provides an additional integrity guarantee against duplicate allocation records.

---

## 🌐 REST API Documentation

All REST APIs are available under:

`/api/v1`

### GET Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/funds` | Retrieve all funds |
| GET | `/api/v1/funds/{symbol}` | Retrieve fund by symbol |
| GET | `/api/v1/sips` | Retrieve all SIPs |
| GET | `/api/v1/sips/user/{userId}` | Retrieve SIPs by user |
| GET | `/api/v1/nav` | Retrieve NAV records |
| GET | `/api/v1/nav/{fundSymbol}/{navDate}` | Retrieve NAV by fund and date |
| GET | `/api/v1/allocations` | Retrieve all allocation records |
| GET | `/api/v1/allocations/user/{userId}` | Retrieve allocation history by user |

### POST Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/funds` | Create a fund |
| POST | `/api/v1/nav` | Create a NAV record |
| POST | `/api/v1/sips` | Create a SIP |

### Example Requests

**Create Fund**

`POST /api/v1/funds`

```json
{
  "symbol": "ICICIPRUDENTIAL",
  "name": "ICICI Prudential Bluechip Fund",
  "category": "LARGE_CAP",
  "active": true
}
```

**Create NAV**

`POST /api/v1/nav`

```json
{
  "fundSymbol": "ICICIPRUDENTIAL",
  "navDate": "2026-12-05",
  "navPrice": 125.75
}
```

**Create SIP**

`POST /api/v1/sips`

```json
{
  "userId": 102,
  "fundSymbol": "ICICIPRUDENTIAL",
  "monthlyAmount": 5000,
  "deductionDay": 5
}
```

### Swagger UI

The application uses Springdoc OpenAPI for interactive API documentation.

Once the application is running:

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

---

## 📸 API Screenshots

### Swagger Overview

![Swagger Overview](docs/screenshots/01-swagger-overview.png)

### GET API Responses

**SIP List Response**

![SIP List Response](docs/screenshots/02-sip-list-response.png)

**User SIPs Response**

![User SIPs Response](docs/screenshots/03-user-sips-response.png)

**NAV History Response**

![NAV History Response](docs/screenshots/04-nav-history-response.png)

**Fund NAV Response**

![Fund NAV Response](docs/screenshots/05-fund-nav-response.png)

**NAV Date Lookup**

![NAV Date Lookup](docs/screenshots/06-nav-date-lookup.png)

**Fund List Response**

![Fund List Response](docs/screenshots/07-fund-list-response.png)

**Fund Details Response**

![Fund Details Response](docs/screenshots/08-fund-details-response.png)

**Allocation History Response**

![Allocation History Response](docs/screenshots/09-allocation-history-response.png)

**User Allocation History**

![User Allocation History](docs/screenshots/10-user-allocation-history.png)

### API Schemas

![API Schemas](docs/screenshots/11-api-schemas.png)

### POST API Responses

**Create Fund**

![Create Fund Response](docs/screenshots/12-create-fund-response.png)

**Create NAV**

![Create NAV Response](docs/screenshots/13-create-nav-response.png)

**Create SIP**

![Create SIP Response](docs/screenshots/14-create-sip-response.png)

### POST Request Schemas

**Create Fund Schema**

![Create Fund Schema](docs/screenshots/15-create-fund-schema.png)

**Create NAV Schema**

![Create NAV Schema](docs/screenshots/16-create-nav-schema.png)

**Create SIP Schema**

![Create SIP Schema](docs/screenshots/17-create-sip-schema.png)

---

## 🧪 Automated Testing

The application uses JUnit and Mockito for automated testing.

Test scenarios include:

- Fund creation and retrieval
- Fund lookup and not-found scenarios
- NAV creation
- Duplicate NAV validation
- SIP creation and retrieval
- SIP retrieval by user
- Scheduler execution
- NAV-based unit calculation
- Missing NAV handling
- Duplicate allocation prevention

### Test Results

Latest recorded Maven test execution:

```text
Tests run: 15
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

Run tests:

```powershell
.\mvnw.cmd clean test
```

---

## 📊 Performance & Scalability Testing

Apache JMeter was used to evaluate API performance under concurrent workloads.

### Test Configurations

| Configuration | Threads | Loops | Total Requests |
|---|---:|---:|---:|
| High Concurrency | 1000 | 100 | 100,000 |
| High Iteration | 100 | 1000 | 100,000 |

### Selected Benchmark Results

**GET `/api/v1/funds`**

| Metric | Result |
|---|---:|
| Samples | 100,000 |
| Average | 39 ms |
| Median | 19 ms |
| P90 | 77 ms |
| P95 | 143 ms |
| P99 | 470 ms |
| Maximum | 3074 ms |
| Error Rate | 0% |
| Throughput | 4987.8 req/sec |

**GET `/api/v1/funds/{symbol}`**

| Metric | Test 1 | Test 2 |
|---|---:|---:|
| Average | 230 ms | 16 ms |
| Median | 205 ms | 6 ms |
| P90 | 419 ms | 44 ms |
| P95 | 571 ms | 70 ms |
| P99 | 996 ms | 133 ms |
| Maximum | 3022 ms | 416 ms |
| Error Rate | 0% | 0% |
| Throughput | 2673.2 req/sec | 3844.4 req/sec |

**GET `/api/v1/sips`**

| Metric | Test 1 | Test 2 |
|---|---:|---:|
| Average | 197 ms | 5 ms |
| Median | 141 ms | 4 ms |
| P90 | 372 ms | 11 ms |
| P95 | 499 ms | 15 ms |
| P99 | 996 ms | 33 ms |
| Maximum | 5264 ms | 201 ms |
| Error Rate | 0% | 0% |
| Throughput | 3903.2 req/sec | 6808.3 req/sec |

**GET `/api/v1/sips/user/{userId}`**

| Metric | Test 1 | Test 2 |
|---|---:|---:|
| Average | 1 ms | 4 ms |
| Median | 1 ms | 3 ms |
| P90 | 2 ms | 9 ms |
| P95 | 3 ms | 14 ms |
| P99 | 6 ms | 35 ms |
| Maximum | 59 ms | 153 ms |
| Error Rate | 0% | 0% |
| Throughput | 9951.2 req/sec | 8724.5 req/sec |

### Scalability Experiment — 200,004 SIP Records

An additional scalability experiment evaluated the all-SIPs endpoint with approximately 200,004 SIP records.

The endpoint retrieves and serializes the complete collection without pagination.

Results from a 50-request test:

| Metric | Result |
|---|---:|
| Records | ~200,004 |
| Requests | 50 |
| Average Response Time | 3118 ms |
| Minimum | 2104 ms |
| Maximum | 6164 ms |
| Error Rate | 0% |
| Throughput | 1.3 req/sec |
| Average Response Size | ~30.7 MB/request |

This experiment demonstrated the performance impact of retrieving and transferring large unpaginated datasets.

It highlights the importance of pagination and bounded collection APIs when designing scalable backend systems.

**Note:** These are historical local benchmark results, not production performance guarantees. Results depend on hardware, JVM state, database state, dataset size, and test configuration.

---

## 🐳 Dockerization

The application and PostgreSQL database are containerized using Docker and Docker Compose.

### Docker Architecture

```text
             Docker Compose
                   |
          +--------+--------+
          |                 |
          v                 v
    Spring Boot App     PostgreSQL
      Container          Container
          |                 |
       Port 8080         Port 5432
          |                 |
          +--------+--------+
                   |
             JDBC Connection
                   |
              Docker Volume
              postgres_data
```

### Docker Implementation

The project includes:

- Multi-stage Dockerfile
- Java 21 runtime image
- Maven build stage
- PostgreSQL 17 container
- Docker Compose orchestration
- PostgreSQL health check
- Application startup dependency on database health
- Environment-based database configuration
- Persistent named volume
- `.dockerignore`
- `.env.example`

The application connects to PostgreSQL through the Docker Compose service name:

```text
jdbc:postgresql://postgres:5432/sip_allocation
```

### Environment Configuration

The project uses `.env` for local Docker Compose credentials.

Example:

```dotenv
POSTGRES_DB=sip_allocation
POSTGRES_USER=sip_admin
POSTGRES_PASSWORD=replace_with_a_strong_password
```

The actual `.env` file is excluded from Git. Only `.env.example` should be committed.

### Database Persistence

PostgreSQL data is stored in a named Docker volume:

`postgres_data`

Normal container shutdown and recreation do not delete the database.

```bash
docker compose down
docker compose up -d
```

**Important:** Avoid `docker compose down -v` unless you intentionally want to delete the database volume and its stored data.

---

## ▶️ Running the Project

### Prerequisites

For Docker deployment:

- Git
- Docker Desktop

For local execution:

- Java 21
- Maven
- PostgreSQL 17

### 1. Clone Repository

```bash
git clone https://github.com/AnuragNikumbh13/sip-allocation-engine.git

cd sip-allocation-engine
```

### 2. Configure Environment

Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

Configure your database password in `.env`.

### 3. Build and Start

```bash
docker compose up --build -d
```

### 4. Verify Containers

```bash
docker compose ps
```

### 5. View Logs

```bash
docker compose logs -f app
```

### 6. Access Swagger

http://localhost:8080/swagger-ui/index.html

### 7. Stop Containers

```bash
docker compose down
```

The named PostgreSQL volume is retained.

---

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot | Application framework |
| Spring Web MVC | REST API development |
| Spring Data JPA | Data access |
| Hibernate | ORM |
| PostgreSQL 17 | Relational database |
| Maven | Build and dependency management |
| JUnit | Automated testing |
| Mockito | Mocking |
| Springdoc OpenAPI | API documentation |
| Docker | Containerization |
| Docker Compose | Container orchestration |
| Apache JMeter | Performance testing |
| Git | Version control |
| GitHub | Source code hosting |

---

## 🚧 Future Improvements

Potential enhancements:

- Pagination and filtering
- Authentication and authorization
- External NAV provider integration
- Payment gateway integration
- Distributed scheduler coordination
- Kafka-based event processing
- Improved transaction management
- Monitoring and observability
- Database migration management using Flyway or Liquibase
- Production deployment configuration

---

## 👨‍💻 Author

**Anurag Nikumbh**

Java Backend Developer | Spring Boot | FinTech

- GitHub: [AnuragNikumbh13](https://github.com/AnuragNikumbh13)
- Project: [SIP Allocation Engine](https://github.com/AnuragNikumbh13/sip-allocation-engine)

---

⭐ If you find this project interesting, feel free to explore the repository!