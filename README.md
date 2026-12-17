# DevConnect – Group C (Spring Boot Lab 01)

## 1. Project Overview

DevConnect is a REST API application that connects developers and projects. This lab completes two modules on top of the instructor's starter repository.

### Developer Module
- Create a developer
- List all developers
- Get developer by ID
- Full update using PUT
- Partial update using PATCH
- Search developers by skill

### Project Module
- Create a project
- List all projects
- Get project by ID
- Full update using PUT
- Partial update using PATCH
- Search projects by skill
- Retrieve projects associated with a developer

Every operation follows the architecture:

HTTP Request → Controller → Service → JPA Repository → PostgreSQL

Controllers accept and return DTOs instead of directly exposing JPA entities.

## 2. Group Information

| Item | Value |
|------|-------|
| Group | C |
| Assignment | Spring Boot Lab 01 |
| Starter Repository | ayushsharmasst/DevConnectGroupC |
| Group Member | Ujjwal Shreshtha 25BCS10287 |

## 3. Technologies Used

- Java 17 (target version)
- Spring Boot 4.1.2
- Spring Web MVC
- Spring Data JPA
- Hibernate
- PostgreSQL
- PostgreSQL JDBC Driver
- Maven
- Postman
- Git and GitHub

The application was built and tested locally using Java 26.0.1 with Java 17 as the compilation target.

### Application Architecture

- Controller: Handles HTTP requests and responses.
- Service: Implements business logic.
- Repository: Handles database operations using Spring Data JPA.
- Model: Defines database entities and relationships.
- DTO: Defines request and response structures.

The original layered architecture of the starter repository has been maintained.

## 4. PostgreSQL Setup

### Database Configuration

| Setting | Default Value | Environment Variable |
|---------|---------------|----------------------|
| JDBC URL | jdbc:postgresql://localhost:5432/devconnectc | DB_URL |
| Username | devconnect_c | DB_USERNAME |
| Password | Must be provided | DB_PASSWORD |

During local testing, PostgreSQL 15.20 was running on port 5433 instead of the default port 5432.

The database URL can be overridden using the DB_URL environment variable.

### Create Database and User

Open pgAdmin or PostgreSQL SQL Shell and execute:

```sql
CREATE USER devconnect_c WITH PASSWORD 'choose-your-own-password';

CREATE DATABASE devconnectc OWNER devconnect_c;
```

To check the PostgreSQL port:

```sql
SHOW port;
```

Database tables are automatically created and updated by Hibernate using:

```properties
spring.jpa.hibernate.ddl-auto=update
```

No additional database creation scripts are required.

The database password is not hard-coded in the application configuration.

## 5. Build and Run

### Prerequisites

- JDK installed
- PostgreSQL installed and running
- Database and database user created
- Postman installed for API testing

### Command Prompt (Windows)

Open a terminal in the project root directory containing pom.xml.

```bat
set "DB_URL=jdbc:postgresql://localhost:5433/devconnectc"
set "DB_USERNAME=devconnect_c"
set "DB_PASSWORD=choose-your-own-password"
```

Replace the password with your PostgreSQL password.

Change port 5433 to 5432 if your PostgreSQL server uses the default port.

Build the project:

```bat
mvnw.cmd clean package
```

Run the application:

```bat
mvnw.cmd spring-boot:run
```

### PowerShell (Windows)

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5433/devconnectc"
$env:DB_USERNAME = "devconnect_c"
$env:DB_PASSWORD = "choose-your-own-password"

.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

### Health Check

Open:

http://localhost:8080/health

Expected response:

```text
Devconnect backend is LIVE and HEALTHY!!!
```

### Troubleshooting

- If password authentication fails, verify the database username, password and PostgreSQL port.
- If DB_PASSWORD cannot be resolved, set the environment variable in the same terminal used to run the application.
- Ensure PostgreSQL is running before starting Spring Boot.
- Ensure port 8080 is available.

## 6. API Endpoints

Base URL:

```text
http://localhost:8080
```

### Developer APIs

| Method | Endpoint | Description | Success Status |
|--------|----------|-------------|----------------|
| POST | /api/v1/developers | Create developer | 201 |
| GET | /api/v1/developers | Get all developers | 200 |
| GET | /api/v1/developers/{id} | Get developer by ID | 200 |
| PUT | /api/v1/developers/{id} | Full update | 200 |
| PATCH | /api/v1/developers/{id} | Partial update | 200 |
| GET | /api/v1/developers/search?skill=Java | Search by skill | 200 |

### Project APIs

| Method | Endpoint | Description | Success Status |
|--------|----------|-------------|----------------|
| POST | /api/v1/projects | Create project | 201 |
| GET | /api/v1/projects | Get all projects | 200 |
| GET | /api/v1/projects/{projectId} | Get project by ID | 200 |
| PUT | /api/v1/projects/{projectId} | Full update | 200 |
| PATCH | /api/v1/projects/{projectId} | Partial update | 200 |
| GET | /api/v1/projects/search?skill=Java | Search by skill | 200 |
| GET | /api/v1/projects/developer/{developerId} | Get projects associated with a developer | 200 |

### HTTP Status Codes

| Status Code | Description |
|-------------|-------------|
| 200 OK | Successful retrieval or update |
| 201 Created | Resource created successfully |
| 400 Bad Request | Missing or invalid request fields |
| 404 Not Found | Requested resource does not exist |
| 409 Conflict | Duplicate email, phone number or project member |

Search operations return an empty list with status 200 when no matching records are found.

## 7. Sample Requests and Responses

### 7.1 Create Developer

POST /api/v1/developers

Request:

```json
{
  "name": "Asha Verma",
  "email": "asha@example.com",
  "phoneNumber": "+91-9876543210",
  "bio": "Backend developer who loves Spring Boot.",
  "yearsOfExperience": 3,
  "city": "Pune",
  "githubUrl": "https://github.com/asha",
  "linkedInUrl": "https://linkedin.com/in/asha",
  "skills": ["Java", "Spring Boot", "PostgreSQL"]
}
```

Example response (201 Created):

```json
{
  "id": 1,
  "name": "Asha Verma",
  "email": "asha@example.com",
  "phoneNumber": "+91-9876543210",
  "bio": "Backend developer who loves Spring Boot.",
  "yearsOfExperience": 3.0,
  "city": "Pune",
  "githubUrl": "https://github.com/asha",
  "linkedInUrl": "https://linkedin.com/in/asha",
  "skills": ["Java", "Spring Boot", "PostgreSQL"],
  "createdAt": "2026-12-15T14:50:00.123456",
  "updatedAt": null
}
```

### 7.2 Get All Developers

GET /api/v1/developers

Returns a list of all developers stored in PostgreSQL.

### 7.3 Get Developer by ID

GET /api/v1/developers/1

Returns the developer with the specified ID.

Returns 404 if the developer does not exist.

### 7.4 Full Update Developer

PUT /api/v1/developers/1

```json
{
  "name": "Asha Verma-Singh",
  "email": "asha@example.com",
  "phoneNumber": "+91-9876543210",
  "bio": "Experienced backend developer.",
  "yearsOfExperience": 4,
  "city": "Bengaluru",
  "skills": ["Java", "Spring Boot", "Docker"]
}
```

### 7.5 Partial Update Developer

PATCH /api/v1/developers/1

```json
{
  "city": "Bengaluru",
  "bio": "Backend developer and mentor."
}
```

Only the provided fields are updated. All other fields remain unchanged.

### 7.6 Search Developers by Skill

GET /api/v1/developers/search?skill=Java

Returns developers possessing the specified skill.

Skill matching is case-insensitive.

### 7.7 Create Project

POST /api/v1/projects

Request:

```json
{
  "projectTitle": "DevConnect Platform",
  "projectDescription": "A platform to connect developers.",
  "ownerId": 1,
  "skills": ["Java", "Spring Boot"],
  "gitHubUrl": "https://github.com/example/devconnect",
  "members": [
    {
      "developerId": 2,
      "role": "MENTOR"
    }
  ]
}
```

The owner and member developer IDs must already exist.

Example response (201 Created):

```json
{
  "projectId": 1,
  "projectTitle": "DevConnect Platform",
  "projectDescription": "A platform to connect developers.",
  "skills": ["Java", "Spring Boot"],
  "gitHubUrl": "https://github.com/example/devconnect",
  "owner": {
    "id": 1,
    "name": "Asha Verma"
  },
  "members": [
    {
      "developerId": 2,
      "developerName": "Ravi Kumar",
      "role": "MENTOR",
      "joinedAt": "2026-12-15T14:51:00.456789"
    }
  ],
  "projectCreatedAt": "2026-12-15T14:51:00.456789"
}
```

### 7.8 Get All Projects

GET /api/v1/projects

Returns all projects stored in PostgreSQL.

### 7.9 Get Project by ID

GET /api/v1/projects/1

Returns the project with the specified ID.

### 7.10 Full Update Project

PUT /api/v1/projects/1

```json
{
  "projectTitle": "DevConnect Platform v2",
  "projectDescription": "An improved developer collaboration platform.",
  "ownerId": 1,
  "skills": ["Java", "Spring Boot", "PostgreSQL"],
  "gitHubUrl": "https://github.com/example/devconnect-v2",
  "members": [
    {
      "developerId": 2,
      "role": "MEMBER"
    }
  ]
}
```

### 7.11 Partial Update Project

PATCH /api/v1/projects/1

```json
{
  "projectDescription": "Now with a patched description."
}
```

### 7.12 Search Projects by Skill

GET /api/v1/projects/search?skill=Spring%20Boot

Returns projects containing the specified skill.

### 7.13 Get Projects by Developer ID

GET /api/v1/projects/developer/1

Returns projects that the developer owns or has joined as a member.

Duplicate projects are excluded from the response.

## 8. Field Descriptions

### Developer Request Fields

| Field | Type | POST / PUT | PATCH |
|-------|------|------------|-------|
| name | String | Required, maximum 100 characters | Optional |
| email | String | Required and unique | Optional |
| phoneNumber | String | Required and unique | Optional |
| bio | String | Required, maximum 1000 characters | Optional |
| yearsOfExperience | Number | Required, 0–60 | Optional |
| city | String | Optional | Optional |
| githubUrl | String | Optional | Optional |
| linkedInUrl | String | Optional | Optional |
| skills | String Array | Optional | Optional |

Skills are provided as names. New skill names are automatically created in the skills table when necessary.

The id, createdAt and updatedAt fields are controlled by the server.

### Developer Response Fields

- id
- name
- email
- phoneNumber
- bio
- yearsOfExperience
- city
- githubUrl
- linkedInUrl
- skills
- createdAt
- updatedAt

Developer projects are not nested in the developer response to avoid recursive JSON structures.

### Project Request Fields

| Field | Type | POST / PUT | PATCH |
|-------|------|------------|-------|
| projectTitle | String | Required, maximum 255 characters | Optional |
| projectDescription | String | Required, maximum 1000 characters | Optional |
| ownerId | Number | Required | Optional |
| skills | String Array | Optional | Optional |
| gitHubUrl | String | Optional | Optional |
| members | Object Array | Optional | Optional |

Each project member contains:

- developerId: ID of an existing developer.
- role: ADMIN, MENTOR or MEMBER.

The default role is MEMBER.

Duplicate project members are rejected with status 409.

Invalid roles are rejected with status 400.

Unknown owner or member IDs return status 404.

### Project Response Fields

- projectId
- projectTitle
- projectDescription
- skills
- gitHubUrl
- projectCreatedAt
- owner
- members

The owner contains the developer ID and name.

Each member contains developerId, developerName, role and joinedAt.

## 9. PUT and PATCH Behaviour

### PUT - Full Update

- All required fields must be provided.
- Existing resource fields are replaced.
- Omitted optional fields are cleared.
- Omitted skills and members become empty lists.
- Resource ID and creation timestamp remain unchanged.

### PATCH - Partial Update

- Only provided fields are updated.
- Omitted fields remain unchanged.
- Explicit null values are treated as omitted fields.
- Optional text fields can be cleared using an empty string.
- Required text fields cannot be blank.
- Providing a skills or members list replaces the existing list.
- Providing an empty list removes all existing entries.
- Duplicate email and phone checks exclude the developer being updated.

## 10. Search and Relationship Rules

### Developer Skill Search

Developer skill search uses the relationship between Developer and Skill entities.

Skill names are matched without case sensitivity.

DISTINCT is used to prevent duplicate developer results.

### Project Skill Search

Project skill search uses the Project.skills collection.

Matching is case-insensitive, and duplicate results are prevented.

### Projects by Developer

The endpoint returns projects that the developer:

- Owns
- Has joined as a project member

Duplicate project results are removed.

An existing developer with no associated projects receives an empty list.

An unknown developer ID returns 404.

## 11. Database Design and Persistence

The application uses PostgreSQL for permanent data storage.

The following tables are automatically managed by Hibernate:

| Table | Purpose |
|-------|---------|
| developers | Stores developer information |
| skills | Stores developer skill names |
| developer_skills | Maps developers to skills |
| projects | Stores project information |
| project_members | Stores project membership and roles |
| project_skills | Stores project skill names |
| project_tech_stack | Retained starter relationship for project technology stack |

### Database Relationships

- Developer and Skill: Many-to-Many
- Developer and owned Project: One-to-Many
- Project and ProjectMember: One-to-Many
- ProjectMember and Developer: Many-to-One
- Project and skill names: Element Collection

Unique constraints are maintained for:

- Developer email
- Developer phone number
- Skill name
- Developer and project membership combination

All CRUD operations use JPA repositories instead of temporary in-memory storage.

## 12. Postman Testing

The Postman collection is available at:

```text
postman/DevConnectGroupC.postman_collection.json
```

The collection contains 42 API requests covering all 13 required operations and additional edge cases.

### Steps to Run the Collection

1. Start PostgreSQL.
2. Start the Spring Boot application.
3. Open Postman.
4. Import the provided Postman collection JSON file.
5. Verify that the baseUrl collection variable is:

```text
http://localhost:8080
```

6. Open the Collection Runner.
7. Select all 42 requests.
8. Set iterations to 1.
9. Execute the collection in its original order, with Developer tests before Project tests.
10. Review the test results.

The collection automatically generates unique emails and phone numbers to avoid duplicate conflicts between test runs.

Created developer and project IDs are stored in collection variables for subsequent requests.

### Test Coverage

- Developer creation
- Developer retrieval
- Developer full update
- Developer partial update
- Developer skill search
- Project creation
- Project retrieval
- Project full update
- Project partial update
- Project skill search
- Projects associated with a developer
- Invalid request handling
- Duplicate email and phone handling
- Unknown resource handling
- Invalid project owner and member handling
- Duplicate project member handling
- Case-insensitive skill matching
- Empty search results

## 13. Testing Results

The application was successfully built and tested locally on Windows 11 using PostgreSQL 15.20 and Postman on 15 December 2026.

### Local Testing Environment

| Component | Value |
|-----------|-------|
| Operating System | Windows 11 |
| Installed Java Version | Java 26.0.1 |
| Java Compilation Target | Java 17 |
| Spring Boot Version | 4.1.2 |
| PostgreSQL Version | 15.20 |
| PostgreSQL Port | 5433 |
| Application Port | 8080 |
| API Testing Tool | Postman |

### Build and Application Testing

| Check | Result |
|-------|--------|
| Maven clean package | Passed |
| Java source compilation | Passed |
| JUnit application context test | Passed |
| PostgreSQL connection | Passed |
| Automatic database table creation | Passed |
| JPA repository initialization | Passed |
| Spring Boot application startup | Passed |
| Health endpoint | Passed |
| All 13 required API operations | Passed |
| PUT and PATCH behaviour | Passed |
| Skill-based searches | Passed |
| Unknown resource handling | Passed |
| Duplicate conflict handling | Passed |
| Developer persistence after restart | Passed |
| Project persistence after restart | Passed |

### Postman Collection Results

| Metric | Result |
|--------|--------|
| Total API Requests | 42 |
| Total Test Assertions | 75 |
| Passed | 75 |
| Failed | 0 |
| Skipped | 0 |
| Errors | 0 |
| Success Rate | 100% |
| Average Response Time | 47 ms |
| Total Execution Time | 6.399 seconds |

All 75 assertions in the provided Postman collection passed successfully.

## 14. Database Persistence Verification

Database persistence was verified after completing the Postman tests.

### Verification Procedure

1. Execute the Postman collection.
2. Create developer and project records.
3. Stop the Spring Boot application.
4. Restart the application using:

```bat
mvnw.cmd spring-boot:run
```

5. Retrieve existing records using:

```text
GET /api/v1/developers
GET /api/v1/projects
```

6. Verify that previously created records remain available.

### Developer Records Retrieved After Restart

| ID | Name | City | Skills |
|----|------|------|--------|
| 1 | Asha Verma-Singh | Bengaluru | Java, Spring Boot, Docker |
| 2 | Ravi Kumar | Delhi | Java, React |

### Project Record Retrieved After Restart

```json
{
  "gitHubUrl": "https://github.com/example/devconnect-v2",
  "members": [],
  "owner": {
    "id": 1,
    "name": "Asha Verma-Singh"
  },
  "projectCreatedAt": "2026-12-15T15:35:12.951488",
  "projectDescription": "Now with a patched description.",
  "projectId": 1,
  "projectTitle": "DevConnect Platform v2",
  "skills": [
    "Java",
    "Spring Boot",
    "PostgreSQL"
  ]
}
```

Both developer records and the project record remained available after restarting the application.

This confirms that the application uses persistent PostgreSQL storage rather than temporary in-memory storage.

The updated project title, patched description, skills and owner relationship were also retained successfully.

## 15. Improvements and Fixes to Starter Code

The following issues in the starter repository were addressed:

- Removed the invalid findByEmailORPhoneNumber repository method.
- Implemented separate email and phone number duplicate checks.
- Corrected the developer skill search query to compare Skill.name instead of the Skill entity.
- Added missing getters and setters to the Skill entity.
- Fixed incorrect null checks in Developer skill handling.
- Removed the conflicting Project.memberIds mapping.
- Used ProjectMember to represent project membership.
- Enabled orphan removal for project members.
- Replaced in-memory Map storage with JPA repositories.
- Implemented all required Developer and Project API operations.
- Introduced request and response DTOs.
- Prevented recursive JSON serialization.
- Implemented service-level request validation.
- Implemented appropriate HTTP status codes.
- Added case-insensitive skill search.
- Retained the starter Project.techStack relationship without exposing it through the API.
- Removed the hard-coded database password from application.properties.
- Added environment-variable-based database configuration.
- Added a Postman collection with automated assertions.

## 16. Security and Configuration

Database credentials are supplied using environment variables.

The actual database password must not be committed to GitHub.

The application does not implement authentication, authorization or pagination because these features are outside the scope of this lab.

The starter repository's historical development password should not be reused.

## 17. Conclusion

The DevConnect Group C Spring Boot Lab 01 implementation has been completed successfully.

Both Developer and Project modules support all 13 required API operations with DTO-based request and response handling, PostgreSQL persistence, appropriate HTTP status codes and service-level validation.

The application was successfully compiled and executed locally.

All 42 Postman requests were executed, and all 75 test assertions passed with zero failures.

Database persistence was verified by restarting the application and retrieving previously created developer and project records.

No failures were observed during the performed local tests.

All required implementation and testing tasks for this lab have been completed.