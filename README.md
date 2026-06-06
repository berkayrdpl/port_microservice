# Port Microservices (Final)

This is a **multi-module Maven** project containing **10 Spring Boot microservices** plus an API Gateway.

## Services & Ports
- api-gateway: **8080**
- auth-service: **8081** (owns `User` data)
- berth-service: **8082** (owns `Berth` data)
- payment-service: **8083** (owns `Payment` data)
- reservation-service: **8084** (owns `Reservation` data)
- reporting-service: **8085**
- notification-service: **8086**
- logging-service: **8087**
- monitoring-service: **8088**
- config-service: **8089**

## Per-service database ownership
Services that persist data use **their own dedicated H2 file database**:
- auth-service: `./data/authdb`
- berth-service: `./data/berthdb`
- payment-service: `./data/paymentdb`
- reservation-service: `./data/reservationdb`

> Each DB is a separate file. No shared database.

## How to run
From the repo root:

```bash
mvn -q -pl auth-service spring-boot:run
mvn -q -pl berth-service spring-boot:run
mvn -q -pl payment-service spring-boot:run
mvn -q -pl reservation-service spring-boot:run
mvn -q -pl reporting-service spring-boot:run
mvn -q -pl notification-service spring-boot:run
mvn -q -pl logging-service spring-boot:run
mvn -q -pl monitoring-service spring-boot:run
mvn -q -pl config-service spring-boot:run
mvn -q -pl api-gateway spring-boot:run
```

## Gateway routes
Gateway runs on **8080** and forwards traffic:
- `/auth/**` -> auth-service
- `/berth/**` -> berth-service
- `/payment/**` -> payment-service
- `/reservation/**` -> reservation-service
- `/reporting/**` -> reporting-service
- `/notification/**` -> notification-service
- `/logging/**` -> logging-service
- `/monitoring/**` -> monitoring-service
- `/config/**` -> config-service

## Example: create a user (through gateway)
```bash
curl -X POST http://localhost:8080/auth/users \
  -H "Content-Type: application/json" \
  -d '{"username":"ali","password":"1234"}'
```

Generated on 2025-12-30.

## CLI Client (terminal UI)
There is also a simple **terminal-based UI** module: `cli-client`.

Run it after starting the gateway + services:

```bash
mvn -pl cli-client spring-boot:run
```

What it can do:
- Register / Login (auth-service)
- List / Create berths (berth-service)
- Create reservation (reservation-service)
- Calculate a simple price and create payment (payment-service)
- Send notification + log entry (notification-service, logging-service)

> Note: Pricing is calculated in the CLI (because the sample services are intentionally minimal).
