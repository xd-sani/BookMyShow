# 🎬 BookMyShow – Movie Ticket Booking REST API

A Spring Boot RESTful backend application for managing a movie ticket booking system. The project follows a layered architecture using Spring Boot, Spring Data JPA, Hibernate, and MySQL.

It provides APIs for managing movies, theatres, screens, shows, seats, users, bookings, and payments. It also implements authentication, password encryption, transactional booking operations, seat availability management, and concurrency protection to prevent double booking.

---

## 🚀 Features

### 🎥 Movie Management
- Create, retrieve, update, and delete movies.
- Search movies.
- Filter movies by language.
- Validate movie information.

### 🏟️ Theatre & Show Management
- Manage theatres and retrieve theatres by city.
- Create and retrieve shows.
- Find shows by movie, screen, and search criteria.
- Validate show timings.
- Prevent overlapping shows on the same screen.
- Automatically generate seat records when a show is created.

### 🎫 Booking Management
- Book multiple seats for a show.
- Validate seat availability before booking.
- Prevent duplicate seat selection.
- Verify that selected seats belong to the requested show.
- Calculate the total booking amount.
- Cancel bookings and release booked seats.
- Prevent repeated cancellation.

### 💳 Payment Management
- Create payment records associated with bookings.
- Maintain payment status.
- Update payment status during booking cancellation.

### 👤 User Management
- Register users.
- Retrieve, update, and delete users.
- Securely encode passwords using BCrypt.
- Exclude passwords from response DTOs.

### 🔐 Security
- Spring Security integration.
- BCrypt password encoding.
- Database-backed user authentication.
- Configured administrator authentication.
- Public access to selected GET endpoints and registration.
- Authentication required for protected operations.

### ⚙️ Reliability & Validation
- Transactional booking and cancellation.
- Pessimistic locking for seat booking.
- Optimistic locking using `@Version`.
- Unique constraint on show-seat combinations.
- Jakarta Bean Validation.
- Centralized exception handling using `@RestControllerAdvice`.

---

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java 17+ | Core programming language |
| Spring Boot 4.0.5 | Backend framework |
| Spring Web | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | ORM implementation |
| MySQL 8.0+ | Relational database |
| H2 Database | Integration testing |
| Spring Security | Authentication and authorization |
| BCrypt | Password encoding |
| Jakarta Validation | Request validation |
| Lombok | Boilerplate reduction |
| Maven | Build and dependency management |
| JUnit 5 | Automated testing |
| Spring Boot Test | Integration testing |
| MockMvc | API and security testing |
| Postman | API testing |

---

## 🏗️ Project Architecture

The application follows a layered architecture:

```text
             Client (Postman / Frontend)
                       |
                       v
             +-------------------+
             |   Controller      |
             |   REST Endpoints  |
             +-------------------+
                       |
                       v
             +-------------------+
             |   Service Layer   |
             |   Business Logic  |
             +-------------------+
                       |
                       v
             +-------------------+
             |   Repository      |
             |   Spring Data JPA |
             +-------------------+
                       |
                       v
             +-------------------+
             |   MySQL Database  |
             +-------------------+
```

### 📂 Project Structure

```text
BookMyShow/
│
├── src/
│   │
│   ├── main/
│   │   │
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── cfs/
│   │   │           └── BookMyShow/
│   │   │               │
│   │   │               ├── controller/
│   │   │               │   ├── Bookingcontroller.java
│   │   │               │   ├── MovieController.java
│   │   │               │   ├── TheaterController.java
│   │   │               │   ├── ShowController.java
│   │   │               │   └── UserController.java
│   │   │               │
│   │   │               ├── service/
│   │   │               │   ├── BookingService.java
│   │   │               │   ├── MovieService.java
│   │   │               │   ├── ShowService.java
│   │   │               │   ├── TheaterService.java
│   │   │               │   └── UserService.java
│   │   │               │
│   │   │               ├── repositry/
│   │   │               │   ├── ShowRepositry.java
│   │   │               │   ├── ShowSeatRepositry.java
│   │   │               │   ├── UserRepo.java
│   │   │               │   └── Other repositories
│   │   │               │
│   │   │               ├── model/
│   │   │               │   ├── Booking.java
│   │   │               │   ├── Movie.java
│   │   │               │   ├── Payment.java
│   │   │               │   ├── Screen.java
│   │   │               │   ├── Seat.java
│   │   │               │   ├── Show.java
│   │   │               │   ├── ShowSeat.java
│   │   │               │   ├── Theater.java
│   │   │               │   └── User.java
│   │   │               │
│   │   │               ├── DTO/
│   │   │               │   ├── BookingReqDto.java
│   │   │               │   ├── MovieDto.java
│   │   │               │   ├── ShowDto.java
│   │   │               │   ├── TheaterDto.java
│   │   │               │   └── UserDto.java
│   │   │               │
│   │   │               ├── security/
│   │   │               │   └── SecurityConfig.java
│   │   │               │
│   │   │               ├── exception/
│   │   │               │   └── GlobalExceptionHandler.java
│   │   │               │
│   │   │               └── BmsApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│       │
│       ├── java/
│       │   └── com/
│       │       └── cfs/
│       │           └── BookMyShow/
│       │               ├── BookingAndShowIntegrationTest.java
│       │               └── CrudAndSecurityIntegrationTest.java
│       │
│       └── resources/
│           └── application.properties
│
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

---

## 🗄️ Database & Entity Relationships

The application uses JPA/Hibernate to manage database entities and their relationships.

### Main Entities

| Entity | Responsibility |
|---|---|
| `Movie` | Stores movie information |
| `Theater` | Stores theatre information |
| `Screen` | Represents screens inside theatres |
| `Seat` | Represents physical theatre seats |
| `Show` | Connects a movie with a screen and show timings |
| `ShowSeat` | Tracks seat availability for individual shows |
| `User` | Stores registered user information |
| `Booking` | Stores booking details and booking status |
| `Payment` | Stores payment information associated with bookings |

### Booking Workflow

```text
             User
               |
               v
          Select Movie
               |
               v
          Select Show
               |
               v
       View Available Seats
               |
               v
          Select Seats
               |
               v
      Validate Seat Availability
               |
               v
        Lock Selected Seats
               |
               v
         Create Booking
               |
               v
       Create Payment Record
               |
               v
       Update Seats to BOOKED
               |
               v
        Booking Confirmed
```

### Seat Status

| Status | Description |
|---|---|
| `AVAILABLE` | Seat is available for booking |
| `BOOKED` | Seat has been booked |

When a booking is cancelled, the associated seats are released and become available again.

---

## 🔒 Concurrency Handling

The project implements concurrency control to prevent multiple users from booking the same seat.

When multiple users attempt to book the same seat:

1. The application validates the requested seat IDs.
2. Pessimistic write locking is applied to the selected show seats.
3. Seat availability is checked inside the transaction.
4. Only one transaction can successfully book a particular seat.
5. Conflicting booking attempts are rejected.

Additional database protections include:

- `@Version` for optimistic locking.
- Unique constraint on `(show_id, seat_id)`.
- Transactional booking and cancellation operations.

---

## 🔐 Security Implementation

Spring Security is used to protect application endpoints.

Implemented features:

- BCrypt password encoding.
- Database-backed user authentication.
- Configured administrator authentication.
- Public access to selected GET endpoints.
- Public user registration.
- Authentication for protected booking and mutation operations.
- Password fields excluded from response DTOs.

---

## ⚙️ Installation & Setup

### Prerequisites

- Java 17 or later
- MySQL 8.0+
- Maven (or the included Maven Wrapper)
- Postman

### 1. Clone the Repository

```bash
git clone https://github.com/xd-sani/BookMyShow.git

cd BookMyShow
```

### 2. Create the MySQL Database

```sql
CREATE DATABASE bms_db;
```

### 3. Configure Environment Variables

Configure your database and administrator credentials using the environment variables supported by `application.properties`.

Example for Windows PowerShell:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/bms_db"
$env:DB_USERNAME="your_username"
$env:DB_PASSWORD="your_password"
$env:ADMIN_USERNAME="admin"
$env:ADMIN_PASSWORD="your_admin_password"
```

Use the exact environment variable names configured in your application.

### 4. Run the Application

**Windows:**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux/macOS:**

```bash
./mvnw spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

---

## 🔄 REST API Endpoints

The following endpoints describe the current reported implementation. Check the controller mappings for exact request parameters and HTTP methods.

### 🎥 Movie APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/movies` | Create a movie |
| GET | `/movies` | Retrieve movies |
| GET | `/movies/{id}` | Retrieve movie by ID |
| PUT | `/movies/{id}` | Update movie |
| DELETE | `/movies/{id}` | Delete movie |
| GET | `/movies/search` | Search movies |
| GET | `/movies/language` | Retrieve movies by language |

### 🏟️ Theatre APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/theater/{id}` | Retrieve theatre by ID |
| GET | `/theater/all` | Retrieve all theatres |
| GET | `/theater/city` | Retrieve theatres by city |
| PUT | `/theater/{id}` | Update theatre |

### 🕐 Show APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/shows/create` | Create a show |
| GET | `/shows/all` | Retrieve all shows |
| GET | `/shows/{id}` | Retrieve show by ID |
| GET | `/shows/movie/{movieId}` | Retrieve shows by movie |
| GET | `/shows/screen/{screenId}` | Retrieve shows by screen |
| GET | `/shows/search` | Search shows |
| GET | `/shows/date-range` | Retrieve shows within a date range |

### 🎫 Booking APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/bookings` | Create a booking |
| GET | `/bookings/{id}` | Retrieve booking by ID |
| GET | `/bookings/user/{userId}` | Retrieve bookings by user |
| PUT | `/bookings/{id}/cancel` | Cancel a booking |

### 👤 User APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/users/create` | Register a user |
| POST | `/users/register` | Register a user |
| GET | `/users/{id}` | Retrieve user by ID |
| GET | `/users/all` | Retrieve all users |
| PUT | `/users/{id}` | Update user |
| DELETE | `/users/{id}` | Delete user |

**Note:** Screen and Seat creation endpoints are not yet implemented.

---

## 🧪 Testing

The project includes automated integration tests using JUnit 5, Spring Boot Test, MockMvc, and an H2 in-memory database.

### Test Coverage

- Show creation and automatic seat generation.
- Prevention of overlapping shows.
- Successful booking and total price calculation.
- Rejection of nonexistent seats.
- Rejection of seats belonging to another show.
- Prevention of already-booked seat selection.
- Booking cancellation and seat release.
- Prevention of repeated cancellation.
- Concurrent booking protection.
- CRUD persistence.
- BCrypt password encoding and password masking.
- Security configuration and request validation.

### Run Tests

**Windows:**

```powershell
.\mvnw.cmd test
```

**Linux/macOS:**

```bash
./mvnw test
```

The integration tests use H2 in MySQL compatibility mode. Additional testing against an actual MySQL database is recommended before deployment.

---

## 📊 HTTP Status Codes

| Status Code | Meaning |
|---|---|
| `200 OK` | Request completed successfully |
| `201 CREATED` | Resource created successfully |
| `204 NO CONTENT` | Resource deleted successfully |
| `400 BAD REQUEST` | Invalid request or validation failure |
| `401 UNAUTHORIZED` | Authentication required |
| `403 FORBIDDEN` | Access denied |
| `404 NOT FOUND` | Requested resource not found |
| `500 INTERNAL SERVER ERROR` | Unexpected server error |

---

## 🔮 Future Improvements

- JWT-based authentication and refresh tokens.
- Screen and Seat management APIs.
- Real payment gateway integration.
- Temporary seat reservation with expiration.
- Redis-based distributed seat locking.
- Swagger / OpenAPI documentation.
- Docker and Docker Compose support.
- CI/CD pipeline.
- Production deployment and monitoring.
- Additional MySQL concurrency and integration testing.

---

## 👨‍💻 Author

**SANI KHAN**

Java Developer | CSE – 4th Year

GitHub: [xd-sani](https://github.com/xd-sani)

---

⭐ If you find this project useful, consider giving the repository a star!
