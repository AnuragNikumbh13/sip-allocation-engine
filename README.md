# Mutual Fund SIP & NAV Allocation Engine

A Spring Boot backend system that manages mutual funds, daily NAV records, investor SIP mandates, automated SIP execution, and NAV-based unit allocation.

The project demonstrates backend engineering concepts relevant to FinTech systems, including financial calculations, scheduled processing, database integrity, REST API development, automated testing, containerization, and performance analysis.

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
- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

---

## 🚀 Key Features

- Mutual fund management
- Daily NAV management
- Investor SIP mandate management
- Automated scheduled SIP execution
- NAV-based unit allocation
- Financial calculations using `BigDecimal`
- Database-enforced idempotency
- PostgreSQL persistence
- DTO-based REST APIs
- Global exception handling
- OpenAPI documentation with Swagger UI
- Automated testing using JUnit and Mockito
- Dockerized Spring Boot application
- Docker Compose orchestration
- Persistent PostgreSQL storage
- Apache JMeter performance testing
- Large dataset scalability experiment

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
             PostgreSQL
```

### Domain Model

```text
              Fund
               |
       +-------+-------+
       |               |
       v               v
    FundNAV        InvestorSIP
                       |
                       v
               SIPAllocationRecord
```

| Entity | Responsibility |
|---|---|
| `Fund` | Stores mutual fund information |
| `FundNAV` | Stores daily NAV records |
| `InvestorSIP` | Stores investor SIP mandates |
| `SIPAllocationRecord` | Stores SIP allocation history |

---

## 💰 SIP Allocation Logic

The system calculates mutual fund units using:

\[
\text{Units Allocated} = \frac{\text{SIP Amount}}{\text{NAV}}
\]

Financial calculations use Java `BigDecimal` to maintain precision.

- Scale: 4 decimal places
- Rounding: `RoundingMode.HALF_UP`

Example:

```text
SIP Amount = ₹5,000
NAV        = ₹125.75

Units = 5000 / 125.75
      = 39.761431...

Final Units = 39.7614
```

---

## ⏰ Scheduled SIP Execution

The application uses Spring Scheduling to identify and process due SIP mandates.

Current development configuration:

```java
@Scheduled(cron = "0 * * * * *")
```

The scheduler runs every minute for demonstration purposes. It processes active SIPs whose deduction day matches the current day of the month.

### Processing Logic

1. Identify active SIP mandates.
2. Check whether the SIP is due.
3. Check whether an allocation already exists for the same SIP and date.
4. Retrieve the relevant fund NAV.
5. Calculate allocated units using `BigDecimal`.
6. Round the result to four decimal places.
7. Save the allocation record.

Missing or invalid NAV data causes the SIP to be skipped.

### Idempotency

The application checks for an existing allocation before creating a new record.

The database also enforces uniqueness through:

```sql
UNIQUE(sip_id, allocation_date)
```

This prevents duplicate allocation records for the same SIP and date.

---

## 🔬 Example End-to-End Flow

The following example demonstrates a complete SIP allocation workflow.

### Step 1 — Create Fund

`POST /api/v1/funds`

```json
{
  "symbol": "ICICIPRUDENTIAL",
  "name": "ICICI Prudential Bluechip Fund",
  "category": "LARGE_CAP",
  "active": true
}
```

### Step 2 — Create NAV

`POST /api/v1/nav`

```json
{
  "fundSymbol": "ICICIPRUDENTIAL",
  "navDate": "2026-12-05",
  "navPrice": 125.75
}
```

### Step 3 — Create SIP

`POST /api/v1/sips`

```json
{
  "userId": 102,
  "fundSymbol": "ICICIPRUDENTIAL",
  "monthlyAmount": 5000,
  "deductionDay": 5
}
```

### Step 4 — Scheduler Finds Due SIP

Example:

```text
User = 102
Fund = ICICIPRUDENTIAL
Amount = ₹5,000
Deduction Day = 5
```

The scheduler checks whether the SIP is active and due on the current day.

### Step 5 — NAV Lookup

```text
NAV = ₹125.75
```

The scheduler looks up the NAV for the relevant fund and execution date.

### Step 6 — Unit Calculation

```text
5000 / 125.75
= 39.761431...
```

Rounded to four decimal places:

```text
39.7614
```

### Step 7 — Allocation Record

The system creates:

`SIPAllocationRecord`

containing:

- SIP
- Allocation Date
- Amount
- NAV
- Units Allocated

### Step 8 — Idempotency

If the scheduler attempts the same SIP again for the same date:

```text
Allocation already exists
         ↓
       Skip
```

No duplicate allocation is created.

### Step 9 — Retrieve Allocation History

Use:

`GET /api/v1/allocations`

Or retrieve a particular user's allocation history:

`GET /api/v1/allocations/user/102`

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
| GET | `/api/v1/allocations` | Retrieve allocation records |
| GET | `/api/v1/allocations/user/{userId}` | Retrieve allocation history by user |

### POST Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/funds` | Create a fund |
| POST | `/api/v1/nav` | Create a NAV record |
| POST | `/api/v1/sips` | Create a SIP |

### Swagger UI

Interactive API documentation is available through Springdoc OpenAPI.

Once the application is running:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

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

**Create Fund Response**

![Create Fund Response](docs/screenshots/12-create-fund-response.png)

**Create NAV Response**

![Create NAV Response](docs/screenshots/13-create-nav-response.png)

**Create SIP Response**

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

Latest recorded Maven test execution:

```text
Tests run: 15
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

Run the test suite:

**Windows PowerShell**

```powershell
.\mvnw.cmd clean test
```

**Linux / macOS**

```bash
./mvnw clean test
```

---

## 📊 Performance & Scalability Testing

Apache JMeter was used to evaluate REST API performance under high request volumes.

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

An additional experiment evaluated the all-SIPs endpoint with approximately 200,004 SIP records.

The endpoint retrieves the complete collection without pagination.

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

This experiment demonstrates the performance impact of retrieving and transferring large unpaginated datasets and highlights the importance of pagination for scalable backend APIs.

*These are historical local benchmark results, not production performance guarantees. Results depend on hardware, JVM state, database state, dataset size, and test configuration.*

---

## 🐳 Run with Docker

The application and PostgreSQL database can be started together using Docker Compose.

### Prerequisites

- Git
- Docker Desktop

### Step 1 — Clone the Repository

```bash
git clone https://github.com/AnuragNikumbh13/sip-allocation-engine.git

cd sip-allocation-engine
```

### Step 2 — Configure Environment Variables

Copy the example environment file.

**Windows PowerShell**

```powershell
Copy-Item .env.example .env
```

**Linux / macOS**

```bash
cp .env.example .env
```

Update the values in `.env` with your database credentials.

Example:

```dotenv
POSTGRES_DB=sip_allocation
POSTGRES_USER=sip_admin
POSTGRES_PASSWORD=replace_with_a_strong_password
```

### Step 3 — Build and Start Containers

```bash
docker compose up --build -d
```

This starts:

- Spring Boot application
- PostgreSQL database

The application waits for the PostgreSQL health check before starting.

### Step 4 — Verify Containers

```bash
docker compose ps
```

### Step 5 — View Application Logs

```bash
docker compose logs -f app
```

### Step 6 — Open Swagger UI

`http://localhost:8080/swagger-ui/index.html`

### Step 7 — Stop Containers

```bash
docker compose down
```

**Database Persistence:** PostgreSQL uses a named Docker volume called `postgres_data`. Normal container shutdown and recreation retain database data.

Avoid `docker compose down -v` unless you intentionally want to delete the database volume and its data.

---

## 💻 Run Locally (Without Docker)

You can also run the Spring Boot application directly on your system using IntelliJ IDEA or the Maven wrapper.

### Prerequisites

- Java 21
- PostgreSQL 17
- Git
- IntelliJ IDEA (optional)

### Step 1 — Clone the Repository

```bash
git clone https://github.com/AnuragNikumbh13/sip-allocation-engine.git

cd sip-allocation-engine
```

### Step 2 — Create a PostgreSQL Database

Open PostgreSQL or pgAdmin and execute:

```sql
CREATE DATABASE sip_allocation;
```

### Step 3 — Configure Database Connection

Update the database connection settings in:

`src/main/resources/application.properties`

Example:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/sip_allocation
spring.datasource.username=YOUR_DB_USERNAME
spring.datasource.password=YOUR_DB_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Use your own PostgreSQL username and password.

### Step 4 — Run the Application

**Windows PowerShell**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS**

```bash
./mvnw spring-boot:run
```

Alternatively, open the project in IntelliJ IDEA and run the main Spring Boot application class.

### Step 5 — Access the Application

Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

OpenAPI JSON:

`http://localhost:8080/v3/api-docs`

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
| JUnit 5 | Automated testing |
| Mockito | Mocking |
| Springdoc OpenAPI | API documentation |
| Docker | Containerization |
| Docker Compose | Container orchestration |
| Apache JMeter | Performance testing |
| Git & GitHub | Version control |

---

## 🚧 Future Improvements

- Pagination and filtering for collection endpoints
- Authentication and authorization
- External NAV provider integration
- Payment gateway integration
- Distributed scheduler coordination
- Kafka-based event processing
- Monitoring and observability
- Database migration management using Flyway or Liquibase

---

## 👨‍💻 Author

**Anurag Nikumbh**

Java Backend Developer | Spring Boot | FinTech

- GitHub: [AnuragNikumbh13](https://github.com/AnuragNikumbh13)
- Project: [SIP Allocation Engine](https://github.com/AnuragNikumbh13/sip-allocation-engine)

---

⭐ If you find this project interesting, feel free to explore the repository!