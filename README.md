# DevConnect API (Lab 01)

Group: **Group A** (`github.com/ayushsharmasst/DevConnect-2`)

Spring Boot REST API for connecting student developers and collaboration projects, backed by PostgreSQL and Spring Data JPA.

---

## Database Setup

1. Install PostgreSQL locally and open `psql`.
2. Create the database and user:
   ```sql
   CREATE USER devconnect_a WITH PASSWORD 'your_password';
   CREATE DATABASE devconnecta OWNER devconnect_a;
   GRANT ALL PRIVILEGES ON DATABASE devconnecta TO devconnect_a;
   ```
3. Create `src/main/resources/application-local.properties` (ignored by git) or set environment variables using `.env.example`:
   ```properties
   DB_URL=jdbc:postgresql://localhost:5432/devconnecta
   DB_USERNAME=devconnect_a
   DB_PASSWORD=your_password
   ```
4. Run the application:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

---

## Endpoints

### Health
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| GET | `/health` | Basic health check |
| GET | `/api/v1/status` | Service status and timestamp |

### Developers (`/api/v1/developers`)
| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| POST | `/api/v1/developers` | Create developer profile | 201, 400, 409 |
| GET | `/api/v1/developers` | List all developers | 200, 404 |
| GET | `/api/v1/developers/{id}` | Get developer by ID | 200, 404 |
| GET | `/api/v1/developers/search?skill=Java` | Search developers by skill | 200, 404 |
| PUT | `/api/v1/developers/{id}` | Full update developer profile | 200, 400, 404, 409 |
| PATCH | `/api/v1/developers/{id}` | Partial update developer profile | 200, 400, 404, 409 |

### Projects (`/api/v1/projects`)
| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| POST | `/api/v1/projects` | Create project for an owner developer | 201, 400, 404 |
| GET | `/api/v1/projects` | List all projects | 200, 404 |
| GET | `/api/v1/projects/{id}` | Get project by ID | 200, 404 |
| GET | `/api/v1/projects/search?skill=Java` | Search projects by skill | 200, 404 |
| GET | `/api/v1/projects/developers/{id}` | Get projects owned by a developer | 200, 404 |
| PUT | `/api/v1/projects/{id}` | Full update project | 200, 400, 404 |
| PATCH | `/api/v1/projects/{id}` | Partial update project | 200, 400, 404 |

---

## Request and Response DTO Fields

### Developer DTOs
- **Create / Update Request (`CreateDeveloperRequestDTO`, `UpdateDeveloperRequestDTO`)**:
  - `name` (required, 2-100 chars)
  - `email` (required, valid email, unique)
  - `phoneNumber` (required, E.164 format like `+919876543210`, unique)
  - `bio` (required)
  - `githubUrl` (optional valid URL)
  - `linkedInUrl` (optional valid URL)
  - `yearsOfExperience` (required, 0-60)
  - `skills` (optional list of skill names, e.g. `["Java", "React"]`)
- **Patch Request (`PatchDeveloperRequestDTO`)**:
  - Same fields as above, all optional.
- **Response (`DeveloperResponse`)**:
  - `developerId`, `name`, `email`, `phoneNumber`, `bio`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skills`, `createdAt`, `updatedAt`.

### Project DTOs
- **Create / Update Request (`CreateProjectRequestDTO`, `UpdateProjectRequestDTO`)**:
  - `projectTitle` (required)
  - `description` (required)
  - `githubUrl` (optional valid URL)
  - `ownerId` (required developer ID)
  - `techStack` (optional list of skill names, e.g. `["Java", "PostgreSQL"]`)
- **Patch Request (`PatchProjectRequestDTO`)**:
  - Same fields as above, all optional.
- **Response (`ProjectResponse`)**:
  - `projectId`, `projectTitle`, `description`, `githubUrl`, `ownerId`, `ownerName`, `techStack`, `createdAt`.

---

## PUT vs PATCH Behavior

- **`PUT` (Full Update)**: Replaces all editable fields on the existing record (while keeping the server-generated ID and `createdAt` unchanged). Omitted optional fields like `githubUrl`, `linkedInUrl`, or `skills` are replaced with `null`/empty.
- **`PATCH` (Partial Update)**: Only non-null fields present in the request body are updated. Any omitted field or explicit `null` field keeps the existing database value unchanged.

---

## Postman Collection & Verification Checklist

Import `DevConnect.postman_collection.json` into Postman to test all endpoints:
1. Create a Developer (`POST /api/v1/developers`) -> `201 Created`.
2. Try creating another Developer with the same email or phone -> `409 Conflict`.
3. List Developers, Get by ID, Search by matching/nonmatching skill (`200` / `404`).
4. Run `PUT` and `PATCH` on the Developer and confirm untouched fields stay intact on `PATCH`.
5. Create a Project (`POST /api/v1/projects`) using `ownerId: 1` -> `201 Created`.
6. Try creating a Project with an unknown `ownerId` -> `404 Not Found`.
7. List Projects, Get by ID, Search by skill, Get by Developer ID (`/api/v1/projects/developers/1`).
8. Run `PUT` and `PATCH` on the Project and confirm untouched fields stay intact on `PATCH`.
9. Restart the Spring Boot app and call `GET /api/v1/developers` and `GET /api/v1/projects` to verify records persisted in PostgreSQL.
