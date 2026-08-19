# CloudProcure Order Service

## Submission identity

- Student Name: `<STUDENT_NAME>`
- Student Number: `<STUDENT_NUMBER>`
- Slack Handle: `<SLACK_HANDLE>`
- GCP Project ID: `<GCP_PROJECT_ID>`

## Role and stack

Java 25, Spring Boot 4.1.0, Spring Data JPA, PostgreSQL, Flyway, OpenFeign, Config/Eureka clients, GCS, Firestore, scheduling, and Actuator. The service owns immutable request/supplier snapshots, purchase order lifecycle, cumulative goods receipts, invoices/documents, idempotent request conversion, and lightweight Procurement reconciliation.

All public APIs are under `/api/orders/**`. Feign calls only the Procurement/Supplier internal contracts through Eureka. A successfully persisted order returns 201 with `procurementSyncStatus=SYNCED` or `PENDING`; the bounded scheduled job retries pending idempotent callbacks.

## Build, test, and run

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean package
$env:SPRING_PROFILES_ACTIVE='local'
$env:DB_USERNAME='<LOCAL_ORDER_USER>'
$env:DB_PASSWORD='<LOCAL_ORDER_PASSWORD>'
$env:CONFIG_SERVER_URL='http://localhost:8888'
.\mvnw.cmd spring-boot:run
```

Default port/health: `8083`, `/actuator/health`. Local documents use `LOCAL_STORAGE_ROOT`; production invoice objects use a private `GCS_BUCKET_NAME` and controlled streaming. Firestore/GCS authenticate via ADC/service identity. No broker, saga framework, or shared database is required.
