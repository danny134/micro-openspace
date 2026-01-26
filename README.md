# OpenSpace Manager - Project Context for AI

## **Project Overview**
**OpenSpace Manager** is a backend application built with **Java** and **Spring Boot**. Its primary purpose is to manage flexible office spaces, specifically focused on handling:
- **Companies**
- **Offices**
- **Floors** (within offices)
- **Desks**
- **Bookings** (employees booking desks)
- **Users** (Employees and Admins)

The system is designed to serve as a REST API for a frontend application (e.g., React/Vue) or mobile app that allows employees to reserve work spots and administrators to manage the layout and resources.

## **Technology Stack**
- **Language:** Java 17 (as per `pom.xml`)
- **Framework:** Spring Boot 4.0.1 (Experimental/Custom)
- **Build Tool:** Maven
- **Database:** PostgreSQL (Runtime), H2 (Test)
- **Persistence:** Spring Data JPA (Hibernate)
- **Security:** Spring Security with JWT (JSON Web Tokens) for authentication and authorization.
- **Real-time:** WebSockets (STOMP)
- **Validation:** Java Bean Validation (Hibernate Validator)
- **Documentation:** Swagger/OpenAPI (SpringDoc 2.8.3)
- **Containerization:** Docker (see `docker-compose.yml`)
- **Utilities:** Lombok

## **Core Domain Models**
1.  **Company**: The top-level entity. An organization that uses the system.
2.  **Office**: A physical building or location belonging to a Company.
3.  **Floor**: A specific level within an Office.
4.  **Desk**: A bookable unit located on a Floor. It has attributes like:
    - `number/identifier`
    - `status` (Available, Occupied, etc.)
    - `equipment` (Monitor, dual screen, etc.)
5.  **User**: Accounts for employees and admins.
    - Roles: `ADMIN`, `USER`.
6.  **Booking**: A reservation of a specific Desk by a User for a specific Date/Time range.

## **Key Features & Workflows**
-   **Authentication**: Users register and login to receive a JWT.
-   **Space Management (Admin)**:
    -   CRUD operations for Companies, Offices, Floors, and Desks.
    -   Define desk capacity and layout.
-   **Booking System (User)**:
    -   Search for available desks by date and location.
    -   Create, View, and Cancel bookings.
    -   Validation rules (e.g., cannot book an occupied desk, user cannot have overlapping bookings).
    -   Real-time updates via WebSockets.
-   **Data Seeding**: Contains a `DataSeeder` to populate the database with initial demo data (admin user, sample offices, etc.) on startup.
-   **Error Handling**: Global exception handling (`GlobalExceptionHandler`) to return standardized JSON error responses.

## **Project Structure**
-   `src/main/java/com/openspace/manager`:
    -   `config/`: Security config, CORS, Seeders, Global Exception handlers.
    -   `controller/`: REST endpoints (API layer).
    -   `service/`: Business logic.
    -   `repository/`: Database interactions (Interfaces extending JpaRepository).
    -   `model/` or `entity/`: JPA Entities mapping to DB tables.
    -   `dto/`: Data Transfer Objects for API requests/responses (e.g., `DeskRequest`, `LoginRequest`).
    -   `security/`: JWT filters, UserDetails implementation.

## **Getting Started**

### 1. Prerequisites
*   Docker Desktop running
*   Java 17 SDK installed

### 2. Start Database
```bash
docker-compose up -d
```

### 3. Run Application
```bash
./mvnw spring-boot:run
```

## API Usage Flow (Quick Start)

1.  **Login** as Admin (`admin@openspace.com` / `admin123`) to get a Token.
2.  **Create Structure**: Create Company, Office, and Floor via `/api/structure/...`.
3.  **Create Desk**: POST to `/api/desks` linked to a Floor.
4.  **Book**: POST to `/api/bookings` (Creates a LOCK).
5.  **Confirm**: POST to `/api/bookings/{id}/confirm` within 5 minutes.

## WebSocket
Connect to `/ws`. Subscribe to `/topic/bookings` for live updates on locks and unlocks.
