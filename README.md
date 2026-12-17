# 🎬 BookMyShow – Movie Ticket Booking REST API

A Spring Boot RESTful backend application for managing a movie ticket booking system. The project follows a layered architecture and uses Spring Data JPA, Hibernate, and MySQL to manage movies, theatres, screens, shows, seats, users, bookings, and payments.

It also implements secure authentication, seat availability management, transactional booking operations, and concurrency protection to prevent multiple users from booking the same seat.

---

## 🚀 Features

### 🎥 Movie Management

- Create, retrieve, update, delete, and search movies.
- Search movies by language.
- Input validation for movie details.

### 🏟️ Theatre & Show Management

- Manage theatres and retrieve theatres by city.
- Create and retrieve shows.
- Find shows by movie, screen, or search criteria.
- Validate show timings.
- Prevent overlapping shows on the same screen.
- Automatically generate seat records for newly created shows.

### 🎫 Booking Management

- Book multiple seats for a particular show.
- Validate seat availability before booking.
- Prevent duplicate seat selection.
- Verify that selected seats belong to the requested show.
- Calculate the total booking amount.
- Cancel bookings and release previously booked seats.
- Prevent repeated cancellation of the same booking.

### 💳 Payment Management

- Create payment records associated with bookings.
- Maintain payment status.
- Update payment status when a booking is cancelled.

### 👤 User Management

- Register users.
- Retrieve, update, and delete user records.
- Store passwords securely using BCrypt.
- Prevent password exposure through DTO responses.

### 🔐 Security

- Spring Security integration.
- BCrypt password encoding.
- Database-backed user authentication.
- Configured administrator authentication.
- Public access to selected movie, show, theatre, and registration endpoints.
- Authentication required for protected operations.

### ⚙️ Reliability & Validation

- Transactional booking and cancellation operations.
- Pessimistic database locking for seat booking.
- Optimistic locking support using `@Version`.
- Unique constraint on show-seat combinations.
- Jakarta Bean Validation.
- Centralized exception handling using `@RestControllerAdvice`.

---

## 🛠️ Tech Stack

| Technology         | Purpose                          |
| ------------------ | -------------------------------- |
| Java               | Core programming language        |
| Spring Boot 4.0.5  | Backend framework                |
| Spring Web         | REST API development             |
| Spring Data JPA    | Database operations              |
| Hibernate          | ORM implementation               |
| MySQL              | Production database              |
| H2 Database        | Integration testing              |
| Spring Security    | Authentication and authorization |
| BCrypt             | Password encryption              |
| Jakarta Validation | Request validation               |
| Lombok             | Boilerplate reduction            |
| Maven              | Dependency and build management  |
| JUnit 5            | Automated testing                |
| MockMvc            | API and security testing         |
| Postman            | API testing                      |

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
             | Business Logic    |
             +-------------------+
                       |
                       v
             +-------------------+
             |   Repository      |
             | Spring Data JPA   |
             +-------------------+
                       |
                       v
             +-------------------+
             |   MySQL Database  |
             +-------------------+
```

### Project Structure

```text
BookMyShow/
│
├── src/
│   ├── main/
│   │   ├── java/com/cfs/BookMyShow/
│   │   │   │
│   │   │   ├── Controller/
│   │   │   ├── Service/
│   │   │   ├── Repository/
│   │   │   ├── Entity/
│   │   │   ├── DTO/
│   │   │   ├── Config/
│   │   │   └── Exception/
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/Your branch is up to date with 'origin/main'.

Changes not staged for commit:
  (use "git add/rm <file>..." to update what will be committed)
  (use "git restore <file>..." to discard changes in working directory)
        modified:   pom.xml
        modified:   src/main/java/com/cfs/BookMyShow/DTO/BookingReqDto.java
        modified:   src/main/java/com/cfs/BookMyShow/DTO/MovieDto.java
        modified:   src/main/java/com/cfs/BookMyShow/DTO/ShowDto.java
        modified:   src/main/java/com/cfs/BookMyShow/DTO/TheaterDto.java
        modified:   src/main/java/com/cfs/BookMyShow/DTO/UserDto.java
        deleted:    src/main/java/com/cfs/BookMyShow/Deleting/Reset.java
        modified:   src/main/java/com/cfs/BookMyShow/controller/Bookingcontroller.java
        modified:   src/main/java/com/cfs/BookMyShow/controller/MovieController.java
        modified:   src/main/java/com/cfs/BookMyShow/controller/TheaterController.java
        modified:   src/main/java/com/cfs/BookMyShow/exception/GlobalExceptionHandler.java
        modified:   src/main/java/com/cfs/BookMyShow/model/Booking.java
        modified:   src/main/java/com/cfs/BookMyShow/model/Movie.java
        modified:   src/main/java/com/cfs/BookMyShow/model/Payment.java
        modified:   src/main/java/com/cfs/BookMyShow/model/Screen.java
        modified:   src/main/java/com/cfs/BookMyShow/model/Seat.java
        modified:   src/main/java/com/cfs/BookMyShow/model/Show.java
        modified:   src/main/java/com/cfs/BookMyShow/model/ShowSeat.java
        modified:   src/main/java/com/cfs/BookMyShow/model/Theater.java
        modified:   src/main/java/com/cfs/BookMyShow/model/User.java
        modified:   src/main/java/com/cfs/BookMyShow/repositry/ShowRepositry.java
        modified:   src/main/java/com/cfs/BookMyShow/repositry/ShowSeatRepositry.java
        modified:   src/main/java/com/cfs/BookMyShow/repositry/UserRepo.java
        modified:   src/main/java/com/cfs/BookMyShow/security/SecurityConfig.java
        modified:   src/main/java/com/cfs/BookMyShow/service/BookingService.java
        modified:   src/main/java/com/cfs/BookMyShow/service/MovieService.java
        modified:   src/main/java/com/cfs/BookMyShow/service/ShowService.java
        modified:   src/main/java/com/cfs/BookMyShow/service/TheaterService.java
        modified:   src/main/java/com/cfs/BookMyShow/service/UserService.java
        modified:   src/main/resources/application.properties

Untracked files:
  (use "git add <file>..." to include in what will be committed)
        src/main/java/com/cfs/BookMyShow/controller/ShowController.java
        src/main/java/com/cfs/BookMyShow/controller/UserController.java
        src/test/java/com/cfs/BookMyShow/BookingAndShowIntegrationTest.java
        src/test/java/com/cfs/BookMyShow/CrudAndSecurityIntegrationTest.java
        src/test/resources/

no changes added to commit (use "git add" and/or "git commit -a")
PS C:\Users\sanik\OneDrive\Desktop\SPRING\BookMyShow> 

│       ├── resources/
│       │   └── application.properties
│       └── java/
│           └── Integration Tests
│
├── pom.xml
└── mvnw
```

---

## 🗄️ Database & Entity Relationships

The application uses JPA/Hibernate to manage entity relationships.

Main entities include:

- **Movie** – Stores movie information.
- **Theater** – Stores theatre information.
- **Screen** – Represents screens inside theatres.
- **Seat** – Represents physical seats.
- **Show** – Connects a movie with a screen and show timings.
- **ShowSeat** – Tracks seat availability for individual shows.
- **User** – Stores registered user information.
- **Booking** – Stores booking details and booking status.
- **Payment** – Stores payment information associated with bookings.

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

| Status    | Description                                   |
| --------- | --------------------------------------------- |
| AVAILABLE | Seat is available for booking                 |
| BOOKED    | Seat has been booked                          |
| CANCELLED | Cancellation-related status, where applicable |

When a booking is cancelled, its seats are released and become available again.

---

## 🔒 Concurrency Handling

One important feature of this project is preventing double booking.

When multiple users attempt to book the same seat simultaneously:

1. The application validates the requested seats.
2. Pessimistic write locking is applied to the selected show seats.
3. The application checks seat availability inside the transaction.
4. Only one transaction can successfully book the same seat.
5. Other conflicting booking attempts are rejected.

Additional database protections include:

- `@Version` for optimistic locking.
- Unique constraint on `(show_id, seat_id)`.
- Transactional booking and cancellation operations.

---

## 🔐 Security Implementation

The project uses Spring Security to protect API endpoints.

Implemented security features:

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

### 2. Create MySQL Database

```sql
CREATE DATABASE bms_db;
```

### 3. Configure Environment Variables

Configure your database credentials and administrator credentials using environment variables.

Example for Windows PowerShell:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/bms_db"
$env:DB_USERNAME="your_username"
$env:DB_PASSWORD="your_password"
$env:ADMIN_USERNAME="admin"
$env:ADMIN_PASSWORD="your_admin_password"
```

Use the environment variable names configured in your `application.properties`.

### 4. Run the Application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

The application starts at:

```text
http://localhost:8080
```

---

## 🔄 REST API Endpoints

The following endpoints are implemented according to the current project implementation.

### 🎥 Movie APIs

| Method | Endpoint           | Description                 |
| ------ | ------------------ | --------------------------- |
| POST   | `/movies`          | Create a movie              |
| GET    | `/movies`          | Retrieve movies             |
| GET    | `/movies/{id}`     | Retrieve movie by ID        |
| PUT    | `/movies/{id}`     | Update movie                |
| DELETE | `/movies/{id}`     | Delete movie                |
| GET    | `/movies/search`   | Search movies               |
| GET    | `/movies/language` | Retrieve movies by language |

### 🏟️ Theatre APIs

| Method | Endpoint        | Description               |
| ------ | --------------- | ------------------------- |
| GET    | `/theater/{id}` | Retrieve theatre by ID    |
| GET    | `/theater/all`  | Retrieve all theatres     |
| GET    | `/theater/city` | Retrieve theatres by city |
| PUT    | `/theater/{id}` | Update theatre            |

### 🕐 Show APIs

| Method | Endpoint                   | Description                        |
| ------ | -------------------------- | ---------------------------------- |
| POST   | `/shows/create`            | Create a show                      |
| GET    | `/shows/all`               | Retrieve all shows                 |
| GET    | `/shows/{id}`              | Retrieve show by ID                |
| GET    | `/shows/movie/{movieId}`   | Retrieve shows by movie            |
| GET    | `/shows/screen/{screenId}` | Retrieve shows by screen           |
| GET    | `/shows/search`            | Search shows                       |
| GET    | `/shows/date-range`        | Retrieve shows within a date range |

### 🎫 Booking APIs

| Method | Endpoint                  | Description               |
| ------ | ------------------------- | ------------------------- |
| POST   | `/bookings`               | Create a booking          |
| GET    | `/bookings/{id}`          | Retrieve booking by ID    |
| GET    | `/bookings/user/{userId}` | Retrieve bookings by user |
| PUT    | `/bookings/{id}/cancel`   | Cancel a booking          |

### 👤 User APIs

| Method | Endpoint          | Description         |
| ------ | ----------------- | ------------------- |
| POST   | `/users/create`   | Register a user     |
| POST   | `/users/register` | Register a user     |
| GET    | `/users/{id}`     | Retrieve user by ID |
| GET    | `/users/all`      | Retrieve all users  |
| PUT    | `/users/{id}`     | Update user         |
| DELETE | `/users/{id}`     | Delete user         |

**Note:** Verify the exact HTTP methods and route mappings in the controllers before using these examples in Postman. Screen and Seat creation endpoints are not yet implemented.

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

```powershell
.\mvnw.cmd test
```

The integration tests use H2 in MySQL compatibility mode. Run additional tests against your actual MySQL database before deploying the application.

---

## 📊 HTTP Status Codes

| Status Code                 | Meaning                               |
| --------------------------- | ------------------------------------- |
| `200 OK`                    | Request completed successfully        |
| `201 CREATED`               | Resource created successfully         |
| `204 NO CONTENT`            | Resource deleted successfully         |
| `400 BAD REQUEST`           | Invalid request or validation failure |
| `401 UNAUTHORIZED`          | Authentication required               |
| `403 FORBIDDEN`             | Access denied                         |
| `404 NOT FOUND`             | Requested resource not found          |
| `500 INTERNAL SERVER ERROR` | Unexpected server error               |

---

## 🔮 Future Improvements

- JWT-based authentication and refresh tokens.
- Screen and Seat management APIs.
- Payment gateway integration.
- Temporary seat reservation with expiration.
- Redis-based distributed seat locking.
- Swagger / OpenAPI documentation.
- Docker and Docker Compose support.
- CI/CD pipeline.
- Production deployment and monitoring.
- Additional MySQL concurrency and integration testing.

---

## 👨‍💻 Author

**MD SANI KHAN**

Java Developer | CSE – 4th Year

GitHub: [https://github.com/xd-sani](https://github.com/xd-sani)

---

⭐ If you find this project useful, consider giving the repository a star!
