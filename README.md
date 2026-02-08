# Spring PetClinic Sample Application

[![Build Status](https://github.com/spring-projects/spring-petclinic/actions/workflows/maven-build.yml/badge.svg)](https://github.com/spring-projects/spring-petclinic/actions/workflows/maven-build.yml)

This is a customized version of the Spring PetClinic application that demonstrates a production-ready feature flag system. The implementation allows for controlled feature rollouts, A/B testing, and user targeting without relying on third-party libraries.

## Getting Started

### Prerequisites

Before running the application, make sure you have:
- **Java 17 or newer** (JDK, not just JRE)
- **Git** (for cloning the repository)
- **Maven** (optional - the project includes a Maven wrapper)

### Running the Application

1. **Clone the repository** (if you haven't already):
   ```bash
   git clone https://github.com/spring-projects/spring-petclinic.git
   cd spring-petclinic
   ```

2. **Start the application** using the Maven wrapper:

   On Windows:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   On macOS/Linux:
   ```bash
   ./mvnw spring-boot:run
   ```

3. **Access the application**:
   - Main application: http://localhost:8080
   - API documentation (Swagger UI): http://localhost:8080/swagger-ui/index.html
   - H2 Database console: http://localhost:8080/h2-console

The application uses an in-memory H2 database that's automatically populated with sample data on startup. No additional configuration is needed for basic usage.

### Running in Your IDE

You can also run the application directly from your IDE:
- **IntelliJ IDEA**: Right-click on `PetClinicApplication.java` and select "Run"
- **Eclipse/STS**: Right-click on the project → Run As → Java Application
- **VS Code**: Use the Spring Boot Dashboard extension

## Feature Flag System

### Overview

This project includes a custom-built feature flag system that enables controlled rollouts of new features. The system was designed with the following goals in mind:

- **Zero external dependencies** - No third-party feature flag libraries
- **Production-ready** - Supports gradual rollouts, user targeting, and kill switches
- **Developer-friendly** - Simple annotation-based API
- **Transparent** - Full visibility through REST API and Swagger UI

### Design Decisions

Several key decisions were made during implementation:

1. **No External Libraries**: Rather than using FF4J, Togglz, or similar frameworks, we built a lightweight system tailored to our needs. This reduces dependencies and gives us full control over the implementation.

2. **Annotation-Based Approach**: Features are protected using the `@FeatureToggle` annotation, which integrates seamlessly with Spring AOP. This keeps feature flag logic separate from business logic.

3. **Deterministic Rollouts**: Percentage-based rollouts use SHA-256 hashing of user identifiers. This ensures that a specific user always gets a consistent experience (no flickering between enabled/disabled states).

4. **Fail-Safe Defaults**: If a feature flag doesn't exist in the database, it defaults to disabled. This prevents accidental feature exposure.

5. **User Identification**: The system can extract user identifiers from method parameters (when specified in the annotation) or from the `X-User-Id` HTTP header. This provides flexibility for different use cases.

6. **No Authentication on Management API**: The feature flag management endpoints are intentionally unauthenticated for this demo. In production, you'd want to add proper authentication and authorization.

### Implemented Features

The following features in the PetClinic application are controlled by feature flags:

| Feature | Flag Name | Controller/Service | What It Controls |
|---------|-----------|-------------------|------------------|
| **Add New Pet** | `add-pet-feature` | `PetController.java` (lines 100, 108) | Allows owners to add new pets to their profile. When disabled, the "Add Pet" form and submission are blocked. |
| **Add Visit** | `add-visit-feature` | `VisitController.java` (lines 86, 94) | Enables scheduling vet visits for pets. When disabled, users cannot create new visit records. |
| **Owner Search** | `owner-search-feature` | `OwnerSearchService.java` (line 19) | Controls the owner search functionality. When disabled, the search feature returns no results. |

Each feature can be independently enabled/disabled, rolled out to a percentage of users, or targeted to specific users via whitelist/blacklist.

## API Documentation

### Base URL

All feature flag management endpoints are available at:
```
http://localhost:8080/api/feature-flags
```

### Interactive Documentation

The easiest way to explore and test the API is through **Swagger UI**:
- URL: http://localhost:8080/swagger-ui/index.html
- Look for the "Feature Flags" section
- You can try out all endpoints directly from the browser

### Core Endpoints

#### 1. List All Feature Flags

```http
GET /api/feature-flags
```

Returns all feature flags with their current configuration.

**Example Response:**
```json
[
  {
    "id": 1,
    "name": "add-pet-feature",
    "enabled": true,
    "description": "Enable add new pet functionality",
    "globallyDisabled": false,
    "rolloutPercentage": 0,
    "whitelistUsers": [],
    "blacklistUsers": [],
    "createdAt": "2026-02-08T17:00:45.488",
    "updatedAt": "2026-02-08T17:00:45.488"
  }
]
```

#### 2. Get Feature Flag by Name

```http
GET /api/feature-flags/name/{name}
```

**Example:**
```bash
curl http://localhost:8080/api/feature-flags/name/add-pet-feature
```

#### 3. Create a New Feature Flag

```http
POST /api/feature-flags
Content-Type: application/json

{
  "name": "new-feature-name",
  "enabled": true,
  "description": "Description of what this feature does"
}
```

**PowerShell Example:**
```powershell
$body = @{
    name = "new-feature-name"
    enabled = $true
    description = "Description of what this feature does"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags" `
  -Method POST `
  -ContentType "application/json" `
  -Body $body `
  -UseBasicParsing
```

#### 4. Update a Feature Flag

```http
PUT /api/feature-flags/{id}
Content-Type: application/json

{
  "name": "add-pet-feature",
  "enabled": false,
  "description": "Temporarily disabled for maintenance"
}
```

**PowerShell Example (Disable a Feature):**
```powershell
$body = @{
    name = "add-pet-feature"
    enabled = $false
    description = "Temporarily disabled for maintenance"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/feature-flags/1" `
  -Method PUT `
  -ContentType "application/json" `
  -Body $body `
  -UseBasicParsing
```

#### 5. Delete a Feature Flag

```http
DELETE /api/feature-flags/{id}
```

**Example:**
```bash
curl -X DELETE http://localhost:8080/api/feature-flags/1
```

#### 6. Evaluate a Feature Flag for a User

```http
GET /api/feature-flags/evaluate?name={flagName}&user={userId}
```

This endpoint lets you test whether a feature would be enabled for a specific user based on the current flag configuration.

**Example:**
```bash
curl "http://localhost:8080/api/feature-flags/evaluate?name=add-pet-feature&user=john.doe@example.com"
```

**Response:**
```json
{
  "flagName": "add-pet-feature",
  "user": "john.doe@example.com",
  "enabled": true
}
```

### Advanced Configuration

Feature flags support several advanced targeting options:

- **Rollout Percentage** (0-100): Gradually roll out features to a percentage of users
- **Whitelist**: Specific users who always see the feature (regardless of percentage)
- **Blacklist**: Specific users who never see the feature (overrides everything)
- **Global Disable**: Emergency kill switch that disables the feature for everyone

These can be set when creating or updating a flag:

```json
{
  "name": "experimental-feature",
  "enabled": true,
  "description": "New experimental UI",
  "rolloutPercentage": 25,
  "whitelistUsers": ["beta-tester@example.com", "admin@example.com"],
  "blacklistUsers": ["problematic-user@example.com"],
  "globallyDisabled": false
}
```

### Response Codes

| Code | Meaning |
|------|---------|
| 200 | Success |
| 201 | Created (for POST requests) |
| 204 | No Content (successful deletion) |
| 400 | Bad Request (validation error) |
| 403 | Forbidden (feature is disabled) |
| 404 | Not Found (flag doesn't exist) |
| 500 | Internal Server Error |

## Database Configuration

By default, the application uses an **H2 in-memory database** that's created fresh each time you start the app. This is perfect for development and testing.

### Using MySQL or PostgreSQL

If you need a persistent database, you can switch to MySQL or PostgreSQL:

1. **Start a database** using Docker:

   For MySQL:
   ```bash
   docker run -e MYSQL_USER=petclinic -e MYSQL_PASSWORD=petclinic \
     -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=petclinic \
     -p 3306:3306 mysql:9.5
   ```

   For PostgreSQL:
   ```bash
   docker run -e POSTGRES_USER=petclinic -e POSTGRES_PASSWORD=petclinic \
     -e POSTGRES_DB=petclinic -p 5432:5432 postgres:18.1
   ```

2. **Run the application** with the appropriate profile:

   For MySQL:
   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
   ```

   For PostgreSQL:
   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
   ```

Alternatively, use the provided `docker-compose.yml`:
```bash
docker compose up mysql
# or
docker compose up postgres
```

## Building a Container

You can build a Docker container image without writing a Dockerfile:

```bash
./mvnw spring-boot:build-image
```

This uses Spring Boot's built-in buildpack support.

## Testing

The project includes comprehensive tests for the feature flag system:

```bash
# Run all tests
./mvnw test

# Run only feature flag tests
./mvnw test -Dtest=FeatureFlagControllerTest
```

For integration testing during development, you can use the test applications:
- `PetClinicIntegrationTests` - Uses H2 with Spring Boot DevTools
- `MySqlTestApplication` - Uses Testcontainers for MySQL
- `PostgresIntegrationTests` - Uses Docker Compose for PostgreSQL

## Project Structure

Key directories and files:

```
spring-petclinic/
├── src/main/java/org/springframework/samples/petclinic/
│   ├── featureflag/          # Feature flag system implementation
│   │   ├── annotation/       # @FeatureToggle annotation
│   │   ├── aspect/           # AOP interceptor
│   │   ├── controller/       # REST API
│   │   ├── domain/           # FeatureFlag entity
│   │   ├── dto/              # Request/Response DTOs
│   │   ├── repository/       # JPA repository
│   │   └── service/          # Business logic
│   ├── owner/                # Owner, Pet, and Visit controllers
│   ├── vet/                  # Veterinarian management
│   └── system/               # System configuration
├── src/main/resources/
│   ├── db/                   # Database initialization scripts
│   ├── static/               # CSS, JavaScript, images
│   └── templates/            # Thymeleaf HTML templates
└── src/test/                 # Unit and integration tests
```

## Contributing

This is a sample application for demonstration purposes. If you find issues or have suggestions:

1. Check the [issue tracker](https://github.com/spring-projects/spring-petclinic/issues)
2. Submit a pull request with your improvements

All commits must include a **Signed-off-by** trailer to indicate agreement with the Developer Certificate of Origin. See [this blog post](https://spring.io/blog/2025/01/06/hello-dco-goodbye-cla-simplifying-contributions-to-spring) for details.

## Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Thymeleaf](https://www.thymeleaf.org/)
- [Spring PetClinic Forks](https://spring-petclinic.github.io/docs/forks.html) - Implementations using different tech stacks

## License

The Spring PetClinic sample application is released under version 2.0 of the [Apache License](https://www.apache.org/licenses/LICENSE-2.0).
