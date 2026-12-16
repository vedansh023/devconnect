# DevConnect API (Group C)

Spring Boot REST API for the **Developer** and **Project** modules using DTOs at the API boundary, service-layer mapping, and Spring Data JPA + PostgreSQL persistence.

## Setup & Database Instructions

1. **PostgreSQL**: Ensure PostgreSQL is running locally on port `5432`.
2. **Database & User**: Create database `devconnectc` and user `devconnect_c` (or configure `spring.datasource.*` in `src/main/resources/application.properties` / environment variables; do not commit production credentials).
3. **Run the application**:
   ```bash
   ./mvnw spring-boot:run
   ```
   The server starts on `http://localhost:8080`.

## Endpoints

### Developer (`/api/v1/developers`)
- `POST /api/v1/developers` — Create a developer (`201 Created`, `409 Conflict` on duplicate email/phoneNumber)
- `GET /api/v1/developers` — List all developers (`200 OK`)
- `GET /api/v1/developers/{id}` — Retrieve developer by ID (`200 OK`, `404 Not Found`)
- `GET /api/v1/developers/search?skill={skill}` — Case-insensitive skill search (`200 OK`)
- `PUT /api/v1/developers/{id}` — Full update (`200 OK`, `404 Not Found`, `409 Conflict`)
- `PATCH /api/v1/developers/{id}` — Partial update; omitted or `null` fields remain unchanged (`200 OK`, `404 Not Found`, `409 Conflict`)

### Project (`/api/v1/projects`)
- `POST /api/v1/projects` — Create a project (`201 Created`, `404 Not Found` if owner/member ID does not exist)
- `GET /api/v1/projects` — List all projects (`200 OK`)
- `GET /api/v1/projects/{projectId}` — Retrieve project by ID (`200 OK`, `404 Not Found`)
- `GET /api/v1/projects/search?skill={skill}` — Case-insensitive skill search (`200 OK`)
- `GET /api/v1/projects/developer/{developerId}` — Retrieve projects by owner developer ID (`200 OK`)
- `PUT /api/v1/projects/{projectId}` — Full update (`200 OK`, `404 Not Found`)
- `PATCH /api/v1/projects/{projectId}` — Partial update; omitted or `null` fields remain unchanged (`200 OK`, `404 Not Found`)

## DTO Contracts

- **Developer**:
  - Request DTOs (`DeveloperCreateRequest`, `DeveloperReplaceRequest`, `DeveloperPatchRequest`): `name`, `phoneNumber`, `email`, `bio`, `city`, `skills`, `linkedInURL`, `githubInURL`, `yearsOfExperience`.
  - Response DTO (`DeveloperResponse`): includes `id`, `createdAt`, `updatedAt` in addition to the profile fields.
- **Project**:
  - Request DTOs (`ProjectCreateRequest`, `ProjectReplaceRequest`, `ProjectPatchRequest`): `projectTitle`, `projectDescription`, `skills`, `projectOwnerId`, `gitHubUrl`, `memberIds`.
  - Response DTO (`ProjectResponse`): includes `projectId` and `projectCreatedAt` in addition to the project fields.

## Postman Collection

Import `DevConnect_Postman_Collection.json` into Postman to test all endpoints.
