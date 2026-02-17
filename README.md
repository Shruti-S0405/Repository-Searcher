# GitHub Repository Searcher

A Spring Boot REST API application for searching GitHub repositories using the GitHub API and storing results in a PostgreSQL database.

## 📋 Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Design Principles & Best Practices](#design-principles--best-practices)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [Database Schema](#database-schema)
- [Contributing](#contributing)

## ✨ Features

- **Search GitHub Repositories**: Search repositories from GitHub API with filters (query, language, sort)
- **Store Results**: Automatically save search results to PostgreSQL database
- **Retrieve Stored Data**: Query stored repositories with filters (language, minimum stars, sort order)
- **Duplicate Handling**: Automatically update existing repositories instead of creating duplicates
- **REST Compliant APIs**: Clean, RESTful endpoint design
- **Comprehensive Error Handling**: Global exception handling with meaningful error messages
- **API Documentation**: Interactive Swagger/OpenAPI documentation
- **High Test Coverage**: 95%+ code coverage with JUnit tests
- **Production Ready**: Proper logging, validation, and configuration

## 🛠️ Tech Stack

- **Java 17**
- **Spring Boot 3.2.2**
  - Spring Web
  - Spring Data JPA
  - Spring Validation
- **PostgreSQL** - Production database
- **H2 Database** - Testing
- **Lombok** - Reduce boilerplate code
- **Springdoc OpenAPI** - API documentation (Swagger)
- **JUnit 5** - Unit & integration testing
- **Mockito** - Mocking framework
- **AssertJ** - Fluent assertions
- **Maven** - Build tool
- **JaCoCo** - Code coverage

## 🏗️ Design Principles & Best Practices

### 1. **Layered Architecture**
```
Controller Layer → Service Layer → Repository Layer → Database
     ↓                 ↓                  ↓
   DTOs          Business Logic      JPA Entities
```

### 2. **Dependency Injection**
- **Constructor-based injection** (RECOMMENDED) for mandatory dependencies
- Benefits: Immutability, testability, thread-safety
- All dependencies are final and injected via constructor

```java
@Service
public class GitHubServiceImpl implements GitHubService {
    private final RestTemplate restTemplate;
    private final RepositoryRepository repositoryRepository;
    
    // Constructor injection - no @Autowired needed
    public GitHubServiceImpl(RestTemplate restTemplate, RepositoryRepository repositoryRepository) {
        this.restTemplate = restTemplate;
        this.repositoryRepository = repositoryRepository;
    }
}
```

### 3. **Interface-Based Programming**
- Controllers depend on service **interfaces**, not implementations
- Enables loose coupling, easy testing, and flexibility
- Follows SOLID principles (Dependency Inversion)

```java
@RestController
public class GitHubRepositoryController {
    private final GitHubService gitHubService; // Interface, not impl
}
```

### 4. **API Naming Conventions**
- Use nouns for resources: `/api/github/repositories`
- HTTP methods for actions: GET (retrieve), POST (create/search)
- RESTful endpoints with proper status codes
- Consistent response structure

### 5. **No Hardcoded Strings**
- All strings defined in `AppConstants.java`
- Easy to maintain and update
- Prevents typos and inconsistencies

```java
public static final String API_BASE_PATH = "/api/github";
public static final String ERROR_INVALID_QUERY = "Search query cannot be null or empty";
```

### 6. **Global Exception Handling**
- Centralized exception handling with `@RestControllerAdvice`
- Consistent error response format
- Proper HTTP status codes
- Handles validation errors, API errors, and unexpected exceptions

### 7. **Validation**
- Bean Validation (JSR-380) with `@Valid`
- Custom validation messages
- Field-level constraints (`@NotBlank`, `@Pattern`)

### 8. **Transaction Management**
- `@Transactional` for database operations
- Read-only transactions for queries
- Automatic rollback on exceptions

### 9. **Code Documentation**
- Comprehensive JavaDocs for all classes and methods
- Explains design decisions and patterns used
- Clear parameter and return value descriptions

### 10. **Test-Driven Development**
- Unit tests for all layers (Controller, Service, Repository)
- Integration tests for database operations
- Mocking external dependencies
- 95%+ code coverage

## 📦 Prerequisites

- **Java 17** or higher
- **Maven 3.6+**
- **PostgreSQL 12+**
- **Git**

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/github-searcher.git
cd github-searcher
```

### 2. Configure PostgreSQL

Create a PostgreSQL database:

```sql
CREATE DATABASE github_searcher;
```

Update `src/main/resources/application.properties` with your PostgreSQL credentials:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/github_searcher
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 3. Build the Project

```bash
mvn clean install
```

### 4. Run Tests

```bash
mvn test
```

### 5. Check Code Coverage

```bash
mvn test jacoco:report
```

View coverage report at: `target/site/jacoco/index.html`

### 6. Run the Application

```bash
mvn spring-boot:run
```

Or run the JAR:

```bash
java -jar target/github-searcher-1.0.0.jar
```

The application will start on: **http://localhost:8080**

### 7. Access Swagger Documentation

Open your browser and navigate to:

```
http://localhost:8080/swagger-ui.html
```

## 📚 API Documentation

### Base URL

```
http://localhost:8080/api/github
```

### Endpoints

#### 1. Search GitHub Repositories

**POST** `/api/github/search`

Searches GitHub repositories and stores results in database.

**Request Body:**
```json
{
  "query": "spring boot",
  "language": "Java",
  "sort": "stars"
}
```

**Query Parameters:**
- `query` (required): Search query string
- `language` (optional): Programming language filter
- `sort` (optional): Sort by `stars`, `forks`, or `updated` (default: `stars`)

**Response (200 OK):**
```json
{
  "message": "Repositories fetched and saved successfully",
  "data": [
    {
      "id": 1,
      "githubId": 123456,
      "name": "spring-boot-example",
      "description": "An example Spring Boot application",
      "owner": "user123",
      "language": "Java",
      "starsCount": 450,
      "forksCount": 120,
      "lastUpdated": "2024-01-15T10:30:00",
      "createdAt": "2024-01-20T14:45:00",
      "updatedAt": "2024-01-20T14:45:00"
    }
  ],
  "totalCount": 1
}
```

#### 2. Get Stored Repositories

**GET** `/api/github/repositories`

Retrieves stored repositories with optional filters.

**Query Parameters:**
- `language` (optional): Filter by programming language
- `minStars` (optional): Minimum stars count (default: 0)
- `sort` (optional): Sort by `stars`, `forks`, or `updated` (default: `stars`)

**Example:**
```
GET /api/github/repositories?language=Java&minStars=100&sort=stars
```

**Response (200 OK):**
```json
{
  "message": "Repositories retrieved successfully",
  "data": [...],
  "totalCount": 10
}
```

#### 3. Get Repository by ID

**GET** `/api/github/repositories/{id}`

Retrieves a specific repository by its database ID.

**Response (200 OK):**
```json
{
  "id": 1,
  "githubId": 123456,
  "name": "spring-boot-example",
  "description": "An example Spring Boot application",
  "owner": "user123",
  "language": "Java",
  "starsCount": 450,
  "forksCount": 120,
  "lastUpdated": "2024-01-15T10:30:00",
  "createdAt": "2024-01-20T14:45:00",
  "updatedAt": "2024-01-20T14:45:00"
}
```

**Response (404 Not Found):**
```json
{
  "timestamp": "2024-01-20T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Repository not found with ID: 999",
  "path": "/api/github/repositories/999"
}
```

#### 4. Health Check

**GET** `/api/github/health`

**Response (200 OK):**
```
GitHub Repository Searcher API is running!
```

### Error Responses

#### Validation Error (400 Bad Request)
```json
{
  "timestamp": "2024-01-20T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for one or more fields",
  "path": "/api/github/search",
  "validationErrors": [
    {
      "field": "query",
      "message": "Query parameter is required and cannot be blank"
    }
  ]
}
```

#### GitHub API Error (502 Bad Gateway)
```json
{
  "timestamp": "2024-01-20T10:30:00",
  "status": 502,
  "error": "Bad Gateway",
  "message": "Failed to fetch data from GitHub API",
  "path": "/api/github/search"
}
```

## 🧪 Testing

### Run All Tests

```bash
mvn test
```

### Run Specific Test Class

```bash
mvn test -Dtest=GitHubServiceImplTest
```

### Generate Coverage Report

```bash
mvn clean test jacoco:report
```

### Test Coverage

The project maintains **95%+ code coverage** across all layers:

- **Controller Tests**: `GitHubRepositoryControllerTest`
  - Tests all endpoints with various scenarios
  - Validates request/response handling
  - Tests error cases

- **Service Tests**: `GitHubServiceImplTest`
  - Tests business logic
  - Mocks external dependencies
  - Covers happy paths and error scenarios

- **Repository Tests**: `RepositoryRepositoryTest`
  - Integration tests with H2 database
  - Tests JPA queries and constraints

### Test Structure

```
src/test/java/
└── com/freightfox/github/
    ├── GithubSearcherApplicationTests.java
    ├── controller/
    │   └── GitHubRepositoryControllerTest.java
    ├── service/
    │   └── GitHubServiceImplTest.java
    └── repository/
        └── RepositoryRepositoryTest.java
```

## 📁 Project Structure

```
github-searcher/
├── src/
│   ├── main/
│   │   ├── java/com/freightfox/github/
│   │   │   ├── GithubSearcherApplication.java
│   │   │   ├── config/
│   │   │   │   ├── RestTemplateConfig.java
│   │   │   │   └── SwaggerConfig.java
│   │   │   ├── constants/
│   │   │   │   └── AppConstants.java
│   │   │   ├── controller/
│   │   │   │   └── GitHubRepositoryController.java
│   │   │   ├── dto/
│   │   │   │   ├── ApiResponse.java
│   │   │   │   ├── GitHubSearchRequest.java
│   │   │   │   ├── GitHubSearchResponse.java
│   │   │   │   └── RepositoryResponse.java
│   │   │   ├── entity/
│   │   │   │   └── Repository.java
│   │   │   ├── exception/
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   ├── GitHubApiException.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   └── ResourceNotFoundException.java
│   │   │   ├── repository/
│   │   │   │   └── RepositoryRepository.java
│   │   │   └── service/
│   │   │       ├── GitHubService.java
│   │   │       └── impl/
│   │   │           └── GitHubServiceImpl.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       ├── java/com/freightfox/github/
│       │   ├── GithubSearcherApplicationTests.java
│       │   ├── controller/
│       │   │   └── GitHubRepositoryControllerTest.java
│       │   ├── service/
│       │   │   └── GitHubServiceImplTest.java
│       │   └── repository/
│       │       └── RepositoryRepositoryTest.java
│       └── resources/
│           └── application.properties
├── pom.xml
├── Postman_Collection.json
└── README.md
```

## 🗄️ Database Schema

### `repositories` Table

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGSERIAL | PRIMARY KEY | Auto-generated ID |
| github_id | BIGINT | NOT NULL, UNIQUE | GitHub repository ID |
| name | VARCHAR(500) | NOT NULL | Repository name |
| description | TEXT | | Repository description |
| owner | VARCHAR(255) | NOT NULL | Repository owner |
| language | VARCHAR(100) | | Programming language |
| stars_count | INTEGER | NOT NULL | Number of stars |
| forks_count | INTEGER | NOT NULL | Number of forks |
| last_updated | TIMESTAMP | NOT NULL | Last updated on GitHub |
| created_at | TIMESTAMP | NOT NULL | Created in database |
| updated_at | TIMESTAMP | NOT NULL | Updated in database |

### Indexes

- `idx_github_id` (UNIQUE) - For fast lookups by GitHub ID
- `idx_language` - For filtering by language
- `idx_stars` - For sorting by stars
- `idx_updated` - For sorting by update date

## 📮 Postman Collection

Import the `Postman_Collection.json` file into Postman to test all API endpoints.

The collection includes:
- All API endpoints with sample requests
- Success and error response examples
- Pre-configured environment variables
- Comprehensive test scenarios

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

### Coding Standards

- Follow Java naming conventions
- Write comprehensive JavaDocs
- Maintain 90%+ test coverage
- Add constants for all strings
- Use interface-based programming
- Follow SOLID principles

## 📄 License

This project is licensed under the MIT License.

## 👥 Authors

- **FreightFox Team**

## 🙏 Acknowledgments

- GitHub API for providing repository data
- Spring Boot community for excellent documentation
- All contributors and testers

---

**Made with ❤️ by FreightFox**
