# OpenSpace Manager Backend

A production-ready Spring Boot backend for a Hot-Desking application.

## Tech Stack
*   **Java**: 25 (Bleeding Edge)
*   **Spring Boot**: 4.0.1
*   **Database**: PostgreSQL 16 (Dockerized)
*   **Security**: JWT + Role Based Access Control (RBAC)
*   **Real-time**: WebSockets (STOMP)

## Features
*   **Multi-tenant Hierarchy**: Company -> Office -> Floor -> Desk
*   **Smart Booking**:
    *   **Locking**: 5-minute temporary hold on desks.
    *   **Auto-Expiry**: Background job cleans up unconfirmed bookings.
    *   **Confirmation**: Two-step booking process.
*   **Real-time Updates**: Map updates instantly via WebSockets when status changes.
*   **Swagger UI**: API Documentation available at `/swagger-ui/index.html`.

## Getting Started

### 1. Prerequisites
*   Docker Desktop running
*   Java 25 SDK installed

### 2. Start Database
```bash
docker-compose up -d
```

### 3. Run Application
```bash
./mvnw spring-boot:run
```
*Note: Ensure your `JAVA_HOME` points to JDK 25 if running from terminal.*

## API Usage Flow (Quick Start)

1.  **Login** as Admin (`admin@openspace.com` / `admin123`) to get a Token.
2.  **Create Structure**: Create Company, Office, and Floor via `/api/structure/...`.
3.  **Create Desk**: POST to `/api/desks` linked to a Floor.
4.  **Book**: POST to `/api/bookings` (Creates a LOCK).
5.  **Confirm**: POST to `/api/bookings/{id}/confirm` within 5 minutes.

## WebSocket
Connect to `/ws`. Subscribe to `/topic/bookings` for live updates on locks and unlocks.
