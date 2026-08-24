# CloudProcure Order Service

Purchase order microservice for the **ProcureFlow Enterprise Procurement System**, developed for the ITS 2130 - Enterprise Cloud Architecture final project.

## Submission Information

- **Student Name:** Thenuri Nethangi Nanayakkara
- **Student ID:** 241711017
- **Module:** ITS 2130 - Enterprise Cloud Architecture
- **GCP Project ID:** `procureflow-eca`
- **Primary Region:** `us-central1`

## Parent Repository

This repository is included as a Git submodule of the CloudProcure Services super-repository:

https://github.com/thenurinethangi/cloudprocure-services

## Live Application

https://procureflow-frontend-7vni4yihhq-uc.a.run.app

## Purpose

The Order Service manages purchase orders created from approved procurement requests.

Main responsibilities include:

- Purchase order creation
- Order lifecycle management
- Supplier integration
- Procurement integration
- Delivery information
- Order status management

## Technology Stack

- Java 25
- Spring Boot 4.1.0
- Spring Data JPA
- PostgreSQL
- Flyway
- Spring Cloud OpenFeign
- Spring Cloud Config Client
- Eureka Client
- Spring Boot Actuator

## API

Main API path:

`/api/orders`

Default application port:

`8083`

Health endpoint:

`/actuator/health`

## Service Communication

The Order Service communicates with other CloudProcure services through service discovery.

Eureka is used to locate Procurement and Supplier service instances instead of depending on fixed application VM addresses.

## Data

Order data is stored in PostgreSQL hosted using **Google Cloud SQL**.

Database schema changes are managed using Flyway migrations.

## GCP Deployment

The service is deployed using:

- Google Compute Engine
- Regional Managed Instance Group
- Multiple VM instances
- Multi-zone deployment
- Autoscaling
- Health Check
- Instance Template
- Custom VPC
- Cloud NAT
- Service Account
- PM2 process management

## Setup / Getting Started

### Prerequisites

- Java 25
- PostgreSQL
- Maven Wrapper included with the project
- Config Server
- Eureka Server
- Procurement Service and Supplier Service for complete service-to-service functionality

### Build and Test

Windows:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean package
```

Linux/macOS:

```bash
./mvnw clean test
./mvnw clean package
```

### Run Locally

Windows PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE="local"
$env:DB_USERNAME="<LOCAL_ORDER_USER>"
$env:DB_PASSWORD="<LOCAL_ORDER_PASSWORD>"
$env:CONFIG_SERVER_URL="http://localhost:8888"

.\mvnw.cmd spring-boot:run
```

Default port:

```text
8083
```

Health endpoint:

```text
http://localhost:8083/actuator/health
```

Production credentials and deployment configuration are supplied externally and are not stored in Git.
