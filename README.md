# Client Document Management API

## Table of Contents
- [Project Description](#project-description)
- [Technology Stack](#technology-stack)
- [Configuration](#configuration)
- [API Endpoints](#api-endpoints)
   - [Authentication Endpoints](#authentication-endpoints)
   - [Client Endpoints](#client-endpoints)
- [Running the Project (Docker)](#running-the-project-docker)
- [Tests](#tests)

## Project Description

The **Client Document Management API** is a RESTful service built with Spring Boot that allows managing clients and their associated documents. The system provides authentication with JWT tokens and user registration, ensuring secure access to API endpoints. Users can perform CRUD operations on clients, including creating, updating, retrieving, deleting, and searching clients by first name. Each client must have at least one document when created, and the system enforces unique tax identifiers and document numbers.

**Business Logic Overview:**
- **Authentication & Authorization:** Users can register and log in to receive a JWT token.
- **Client Management:** Create (with at least one document), update (partial updates only), retrieve, delete, and search clients.
- **Document Management:** Clients can have multiple documents, and document numbers must be unique.
---

## Technology Stack

- **Java 21**
- **Spring Boot 3.5.7**
- **Database:** H2 (in-memory)
- **JWT:** io.jsonwebtoken (jjwt)
- **API Documentation:** Springdoc OpenAPI (Swagger UI)
- **Build Tool:** Maven (included in Docker image, no separate installation required)
---

## Configuration

Before running the application, you need to configure the JWT secret key in the [`application.yml`](src/main/resources/application.yml) file.
**Important:** Replace the default JWT secret with your own secure key for production use.
```yaml
jwt:
  secret: YOUR_SECRET_KEY_HERE  # Replace with your own secret key (at least 256 bits for HS256)
  expiration: 86400000  # Token expiration time in milliseconds (default: 24 hours)
```

**Security Note:** The default key `TEST_KEY_FOR_DEVELOPMENT_1234567` is for development purposes only. **Never use this key in production!** Generate a strong, random secret key for production environments.

---

## API Endpoints

### Authentication Endpoints
- **POST /api/auth/register** – Registers a new user with username and password.
- **POST /api/auth/login** – Authenticates a user and returns a JWT token.

### Client Endpoints
- **POST /api/clients** – Creates a new client with **at least one document**, validating unique tax identifier and document numbers.
- **GET /api/clients/{id}** – Retrieves a client by ID along with associated documents.
- **PATCH /api/clients/{id}** – Updates only the fields from `ClientUpdateDto` for an existing client.
- **DELETE /api/clients/{id}** – Deletes a client and all associated documents.
- **GET /api/clients/search?firstName={firstName}** – Returns a list of clients matching the first name **case-insensitively**.

---

## Running the Project (Docker)

1. **Build the Docker image:**
```bash
docker build -t client-document-api .
```

2. **Run the container:**

```bash
docker run -p 8080:8080 client-document-api
```

3. **Access the API:**
   Swagger UI is available at: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

## Tests

Unit tests are automatically executed as part of the Docker image build process. The test execution is included as a separate stage in the [`Dockerfile`](Dockerfile). This ensures that the application is only built and packaged if all tests pass successfully. For more details on the build process, see the [Running the Project (Docker)](#running-the-project-docker) section.

**Note:** Tests run only during the Docker build stage and are not executed at container runtime.