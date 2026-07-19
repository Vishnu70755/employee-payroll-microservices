# Employee Payroll Microservices

Two independent Spring Boot microservices communicating over REST:

- **employee-service** (port 8081) — owns employee master data, exposes CRUD REST APIs, backed by its own database.
- **payroll-service** (port 8082) — owns payslip generation. It has **no direct database access to employee data** — it calls `employee-service` over HTTP (via `RestTemplate`) to fetch an employee's base salary, then applies payroll rules and persists the payslip in its own database.

This separation (each service owns its own data, services talk only over REST, no shared database) is the core microservices principle this project demonstrates.

## Prerequisites
- Java 25+
- Maven 3.6+
- (Optional) MySQL 8+ — both services default to an in-memory H2 database so you can run this immediately with zero setup. Switch to MySQL later by editing `application.properties` in each service (instructions inside the file).

## Running locally

Open two terminals.

**Terminal 1 — employee-service:**
```bash
cd employee-service
mvn spring-boot:run
```
Runs on `http://localhost:8081`

**Terminal 2 — payroll-service:**
```bash
cd payroll-service
mvn spring-boot:run
```
Runs on `http://localhost:8082`

## Demo flow (curl)

**1. Create an employee:**
```bash
curl -X POST http://localhost:8081/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Vishnu Vardhan",
    "email": "vishnu@example.com",
    "department": "Engineering",
    "designation": "Software Engineer",
    "baseSalary": 50000,
    "joiningDate": "2025-01-15"
  }'
```
Note the `id` returned in the response (e.g. `1`).

**2. Verify employee exists:**
```bash
curl http://localhost:8081/api/employees/1
```

**3. Generate a payslip (this is the inter-service call — payroll-service fetches employee #1 from employee-service):**
```bash
curl -X POST http://localhost:8082/api/payroll/generate/1
```
Response includes `basic`, `hra`, `deductions`, and `netPay` computed from the fetched base salary.

**4. Get the latest payslip:**
```bash
curl http://localhost:8082/api/payroll/1
```

**5. Get full payslip history:**
```bash
curl http://localhost:8082/api/payroll/history/1
```

**6. Test the failure path** — stop employee-service (Ctrl+C in Terminal 1), then retry step 3. You'll get a `503 Service Unavailable` with a clear message, demonstrating the service correctly handles its dependency being down — a real microservices concern worth mentioning in an interview.

## What to say about this in an interview

- "Two Spring Boot microservices, each owning its own data — no shared database."
- "payroll-service depends on employee-service at runtime via a REST call through RestTemplate; I handle the case where that call fails or the employee doesn't exist with custom exceptions mapped to proper HTTP status codes (404, 503)."
- "Each service has its own `application.properties`, own port, own DB config — they could be deployed and scaled independently."
- Fair follow-up to expect: "Why not use Feign or WebClient?" — Answer honestly: RestTemplate is the simplest synchronous option and was the right scope for a first microservices project; Feign/WebClient with service discovery (Eureka) would be the natural next iteration.

## Suggested next steps (optional, to go further)
- Add Eureka service discovery instead of hardcoded URLs
- Add an API Gateway (Spring Cloud Gateway) in front of both services
- Deploy both to Render (same pattern as your Jobs project) and add live links to your resume
