# DevConnect (Group C)

Spring Boot REST API for DevConnect built by Group C. It handles developer profiles, skills, projects, and project memberships using Spring Data JPA and PostgreSQL.

## What's Inside

- `model/` - JPA entities (`Developer`, `Project`, `Skill`, `ProjectMember`, `ProjectMemberRole`)
- `repository/` - `DeveloperRepository`, `ProjectRepository`, and `SkillRepository` with derived queries and JPQL (`DISTINCT` joins for skill search and developer projects)
- `dto/` - Separate request DTOs for `POST`, `PUT`, and `PATCH`, plus single and list response DTOs so entities are never exposed directly in controllers
- `mapper/` - `DeveloperMapper` and `ProjectMapper` to convert entities into clean response objects
- `service/` & `service/impl/` - Business logic, relationship lookups (`ownerId`, `memberIds`, skills), conflict checks, and partial update handling
- `controller/` - REST endpoints under `/api/v1/developers` and `/api/v1/projects`

## Local PostgreSQL Setup

Database credentials are not committed to Git. `src/main/resources/application.properties` uses environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`).

Create the database and user locally in PostgreSQL:

```sql
CREATE DATABASE devconnectc;
CREATE USER devconnect_c WITH ENCRYPTED PASSWORD 'your_password_here';
GRANT ALL PRIVILEGES ON DATABASE devconnectc TO devconnect_c;
\c devconnectc
GRANT ALL ON SCHEMA public TO devconnect_c;
```

Run the app in PowerShell:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/devconnectc"
$env:DB_USERNAME="devconnect_c"
$env:DB_PASSWORD="your_password_here"
.\mvnw.cmd spring-boot:run
```

You can also put your password inside `src/main/resources/application-local.properties` (ignored by `.gitignore`) and run with `-Dspring-boot.run.profiles=local`.

If you previously ran the starter code on the same database, drop the old `project_members` and `project_skills` tables once so Hibernate recreates `project_members` cleanly:

```sql
DROP TABLE IF EXISTS project_members, project_skills CASCADE;
```

## PUT vs PATCH

- `PUT` replaces all editable fields on the record. Any omitted optional field becomes `null` and omitted lists are cleared. Server fields (`id` / `projectId`, `createdAt` / `projectCreatedAt`) stay intact.
- `PATCH` only updates the fields you send. Omitted fields stay untouched. Sending `null` on optional fields (`city`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `gitHubUrl`) clears them, while sending `null` on required fields (`name`, `email`, `phoneNumber`, `bio`, `projectTitle`, `projectDescription`, `ownerId`) returns `400 Bad Request`.

## API Endpoints

You can import `postman_collection.json` directly into Postman. Default base URL is `http://localhost:8081`.

### Developers (`/api/v1/developers`)

- `POST /api/v1/developers` - Create a developer (`201`, `409` on duplicate email/phone, `404` on unknown skillId)
- `GET /api/v1/developers` - List all developers (`200`)
- `GET /api/v1/developers/{id}` - Get developer by ID (`200`, `404`)
- `PUT /api/v1/developers/{id}` - Full update (`200`, `404`, `409`)
- `PATCH /api/v1/developers/{id}` - Partial update (`200`, `400`, `404`, `409`)
- `GET /api/v1/developers/search?skill={skill}` - Search developers by skill (`200`)

Sample `POST /api/v1/developers` body:

```json
{
  "name": "Aarav Sharma",
  "email": "aarav.sharma@example.com",
  "phoneNumber": "9876543210",
  "bio": "Backend Java and Spring Boot engineer",
  "city": "Bengaluru",
  "yearsOfExperience": 4.5,
  "githubUrl": "https://github.com/aarav",
  "linkedInUrl": "https://linkedin.com/in/aarav",
  "skills": ["Java", "Spring Boot", "PostgreSQL"]
}
```

Sample single response:

```json
{
  "id": 1,
  "name": "Aarav Sharma",
  "email": "aarav.sharma@example.com",
  "phoneNumber": "9876543210",
  "bio": "Backend Java and Spring Boot engineer",
  "city": "Bengaluru",
  "yearsOfExperience": 4.5,
  "githubUrl": "https://github.com/aarav",
  "linkedInUrl": "https://linkedin.com/in/aarav",
  "skills": [
    { "id": 1, "name": "Java" },
    { "id": 2, "name": "Spring Boot" }
  ],
  "ownedProjectIds": [1],
  "joinedProjectIds": [],
  "createdAt": "2026-12-15T16:04:18.427149",
  "updatedAt": null
}
```

### Projects (`/api/v1/projects`)

- `POST /api/v1/projects` - Create a project (`201`, `404` on unknown owner/member/skill ID, `409` on duplicate title for same owner)
- `GET /api/v1/projects` - List all projects (`200`)
- `GET /api/v1/projects/{projectId}` - Get project by ID (`200`, `404`)
- `PUT /api/v1/projects/{projectId}` - Full update (`200`, `404`, `409`)
- `PATCH /api/v1/projects/{projectId}` - Partial update (`200`, `400`, `404`, `409`)
- `GET /api/v1/projects/search?skill={skill}` - Search projects by tech stack skill (`200`)
- `GET /api/v1/projects/developer/{developerId}` - Get projects where the developer is owner or member (`200`, `404` if developer does not exist)

Sample `POST /api/v1/projects` body:

```json
{
  "projectTitle": "DevConnect Hub",
  "projectDescription": "Collaboration platform for developers",
  "gitHubUrl": "https://github.com/devconnect/hub",
  "ownerId": 1,
  "memberIds": [2],
  "techStack": ["Java", "Docker", "PostgreSQL"]
}
```

Sample single response:

```json
{
  "projectId": 1,
  "projectTitle": "DevConnect Hub",
  "projectDescription": "Collaboration platform for developers",
  "gitHubUrl": "https://github.com/devconnect/hub",
  "owner": {
    "id": 1,
    "name": "Aarav Sharma",
    "email": "aarav.sharma@example.com"
  },
  "members": [
    {
      "developerId": 2,
      "developerName": "Meera Nair",
      "role": "MEMBER",
      "joinedAt": "2026-12-15T16:04:20.055681"
    }
  ],
  "techStack": [
    { "id": 1, "name": "Java" },
    { "id": 5, "name": "Docker" }
  ],
  "projectCreatedAt": "2026-12-15T16:04:20.055681"
}
```

## Testing Notes

Tested locally against PostgreSQL with `curl` across all Developer and Project endpoints:
- Create (`201`), list (`200`), get by ID (`200`), and unknown ID (`404`)
- Duplicate developer email/phone (`409`) and duplicate project title per owner (`409`)
- `PUT` full update preserving `id` and `createdAt`
- `PATCH` partial update keeping omitted fields unchanged and clearing optional fields on explicit `null`
- Case-insensitive skill search for both matching skills and empty results
- Projects by developer ID returning projects for both owners and members, and `404` for unknown developer IDs
