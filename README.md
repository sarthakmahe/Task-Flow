# TaskFlow - Task Management Application

## Overview

TaskFlow is a Spring Boot-based task management application that helps users create, search, sort, track, and manage daily tasks efficiently. It provides a responsive Thymeleaf web interface along with REST APIs for task operations.

## Features

- Create, update, and delete tasks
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
- Bootstrap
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

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/tasks` | Get tasks with search and pagination |
| GET | `/api/tasks/{id}` | Get task by ID |
| POST | `/api/tasks` | Create a new task |
| PUT | `/api/tasks/{id}` | Update an existing task |
| PATCH | `/api/tasks/{id}/toggle` | Toggle task completion status |
| DELETE | `/api/tasks/{id}` | Delete a task |

### Create Task Request

```json
{
  "title": "Buy groceries"
}
```

## Web Routes

| Method | Endpoint | Description |
|---|---|---|
| GET | `/tasks` | View, search, sort, and paginate tasks |
| POST | `/tasks` | Create a new task |
| GET | `/tasks/{id}/toggle` | Toggle task completion |
| GET | `/tasks/{id}/delete` | Delete a task |

## Validation and Exception Handling

- Task titles are required and must be between 1 and 200 characters.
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
- User-specific task management
- Docker support
- Additional unit and integration testing

## Author

**Sarthak Maheshwari**

GitHub: https://github.com/sarthakmahe