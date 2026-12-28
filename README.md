# TaskFlow - Task Management Application

## Overview

TaskFlow is a Spring Boot-based task management application that helps users create, search, sort, track, and manage daily tasks efficiently. It provides a responsive Thymeleaf web interface along with REST APIs for task operations.

## Features

- Create, edit, and delete tasks with optional descriptions
- Mark tasks as completed or pending
- Search tasks by title
- Sort tasks by newest, oldest, title, or status
- Pagination for task listing
- Input validation using Bean Validation
- Global exception handling for web and REST APIs
- RESTful API endpoints
- Swagger/OpenAPI documentation
- Dark mode with saved user preference
- Responsive user interface
- MySQL database integration
- User authentication and JWT-based security

## Tech Stack

### Backend
- Java 17
- Spring Boot
- Spring MVC
- Spring Data JPA
- Hibernate
- Spring Security
- JWT Authentication
- MySQL
- Bean Validation

### Frontend
- Thymeleaf
- HTML5
- CSS3
- JavaScript

### Tools
- Maven
- Swagger/OpenAPI
- Git and GitHub

## Project Structure


src/main/java/in/sarthak
├── config
├── controller
├── dto
├── exception
├── models
├── repository
├── security
└── services

src/main/resources
├── application.properties
├── templates
└── static

src/test/java/in/sarthak


## Getting Started

### Prerequisites

- Java 17 or higher
- Maven
- MySQL

### Clone the Repository

```bash
git clone https://github.com/sarthakmahe/Task-Flow.git
cd Task-Flow
```

### Configure Database

Create a MySQL database and update `src/main/resources/application.properties` with your database credentials.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/YOUR_DATABASE
spring.datasource.username=root
spring.datasource.password=your_password
```

Make sure to replace `YOUR_DATABASE` and `your_password` with your actual database name and password.

### Run the Application

Using Maven:

```bash
mvn spring-boot:run
```

Or using Maven Wrapper on Windows:

```bash
.\mvnw.cmd spring-boot:run
```

### Application URL

```text
http://localhost:8080/tasks
```

### Swagger UI

```text
http://localhost:8080/swagger-ui.html
```

### OpenAPI Documentation

```text
http://localhost:8080/api-docs
```

## API authentication

The REST endpoints under `/api/tasks` require authentication. Create an account or sign in to receive a JWT:

```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"username":"alex","password":"example-password"}'
```

The response contains `token`, `tokenType` (Bearer), and `username`. Send the token as `Authorization: Bearer <token>` for task requests. In Swagger UI, click **Authorize** and paste the token. The web app also authenticates with its `TASKFLOW_TOKEN` cookie. Each account can access only its own tasks.

Usernames must be 3–50 characters using letters, numbers, dots, hyphens, or underscores. Passwords must be 8–72 characters. `POST /api/auth/login` accepts the same JSON and returns the same token response; `POST /api/auth/signup` returns `201` on success and `409` if the username is taken.

## API endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/signup` | Create an account and receive a token |
| POST | `/api/auth/login` | Sign in and receive a token |
| GET | `/api/tasks` | List your tasks, with optional title search and pagination |
| GET | `/api/tasks/{id}` | Get one of your tasks |
| POST | `/api/tasks` | Create a pending task (`201`) |
| PUT | `/api/tasks/{id}` | Replace a task's title and description |
| PATCH | `/api/tasks/{id}/toggle` | Switch between pending and completed |
| DELETE | `/api/tasks/{id}` | Delete a task (`204`) |

### Create or edit a task

Both `POST /api/tasks` and `PUT /api/tasks/{id}` accept:

```json
{
  "title": "Buy groceries",
  "description": "Milk, bread, and coffee"
}
```

The title is required, cannot be blank, and has a maximum of 200 characters. The description is optional and has a maximum of 2,000 characters. On update, omitting it or submitting a blank value clears the existing description. Editing does not change completion status. A task response looks like:

```json
{
  "id": 1,
  "title": "Buy groceries",
  "description": "Milk, bread, and coffee",
  "completed": false
}
```

For example, after obtaining a token:

```bash
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"title":"Buy groceries","description":"Milk and bread"}'
```

### Search, sort, and paginate

`GET /api/tasks` accepts `q` for a case-insensitive title search, `page` (zero-based), `size`, and Spring Data `sort` parameters. The defaults are page 0, size 5, and `id` descending. For example, `/api/tasks?q=groceries&page=0&size=5&sort=title,asc` searches titles and sorts by title. The response is a Spring Data page with task objects in `content`, plus pagination metadata including `totalElements` and `totalPages`.

Validation errors return `400` with field messages; unauthenticated task requests return `401`, and a missing task or a task owned by another user returns `404`.

## Web routes

| Method | Endpoint | Description |
|---|---|---|
| GET | `/` | Homepage |
| GET | `/auth/login` | Sign-in and account creation page |
| POST | `/auth/signup`, `/auth/login`, `/auth/logout` | Account actions |
| GET | `/tasks` | View, search, sort, and paginate tasks |
| POST | `/tasks` | Create a task |
| POST | `/tasks/{id}/edit` | Update its title and description |
| POST | `/tasks/{id}/toggle` | Toggle completion |
| POST | `/tasks/{id}/delete` | Delete a task |

Web forms use CSRF tokens. API requests under `/api/**` do not use CSRF tokens.

## Validation and Exception Handling

- Task titles are required and must be between 1 and 200 characters.
- Descriptions are optional and must be at most 2,000 characters.
- Task IDs must be positive.
- Page numbers cannot be negative.
- REST validation errors return structured JSON responses.
- Web validation errors redirect to the tasks page with an appropriate error message.
- Global exception handlers manage application errors.

## Security

- User authentication using Spring Security.
- JWT-based authentication.
- Password encryption using BCrypt.
- Protected application endpoints.

## Future Enhancements

- Task priority management
- Due dates and reminders
- Advanced status filters
- Docker support
- Additional unit and integration testing

## Author

**Sarthak Maheshwari**

GitHub: https://github.com/sarthakmahe