# 🎬 BookMyShow – Spring Boot REST Project

A production-style RESTful API built using **Spring Boot** to manage a movie ticket booking system with **MySQL** database, **JPA/Hibernate** ORM, and clean layered architecture.

---

## ✅ This Project Demonstrates

* REST API design with Spring Boot
* Full CRUD operations
* Layered architecture (Controller → Service → Repository)
* JPA/Hibernate entity relationships (`@OneToMany`, `@ManyToOne`)
* Bean Validation with `@Valid`
* HTTP status codes with `ResponseEntity`
* `@RestController`, `@RequestMapping`, `@PathVariable`, `@RequestBody`
* MySQL database integration
* Lombok for boilerplate reduction

---

## 🚀 Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Core Language |
| Spring Boot 4.0.5 | Framework |
| Spring Data JPA | ORM / Database Layer |
| Hibernate | JPA Implementation |
| MySQL | Relational Database |
| Lombok | Boilerplate Reduction |
| Spring Validation | Input Validation |
| Maven | Build Tool |
| Postman | API Testing |

---

## 📂 Project Structure

```
com.cfs.BMS
│
├── controller
│     ├── MovieController.java
│     ├── TheatreController.java
│     ├── ShowController.java
│     ├── BookingController.java
│     └── UserController.java
│
├── service
│     ├── MovieService.java
│     ├── TheatreService.java
│     ├── ShowService.java
│     ├── BookingService.java
│     └── UserService.java
│
├── repository
│     ├── MovieRepository.java
│     ├── TheatreRepository.java
│     ├── ShowRepository.java
│     ├── BookingRepository.java
│     └── UserRepository.java
│
├── entity
│     ├── Movie.java
│     ├── Theatre.java
│     ├── Show.java
│     ├── Booking.java
│     ├── Seat.java
│     └── User.java
│
└── BMSApplication.java
```

---

## 📘 Entity Diagrams

### 🎥 Movie

```
+---------------------------+
|          Movie            |
+---------------------------+
| - id        : Long        |
| - title     : String      |
| - genre     : String      |
| - language  : String      |
| - duration  : int         |
| - rating    : double      |
+---------------------------+
| + getId()                 |
| + getTitle()              |
| + getGenre()              |
| + getLanguage()           |
| + getDuration()           |
| + getRating()             |
+---------------------------+
```

### 🏟️ Theatre

```
+---------------------------+
|         Theatre           |
+---------------------------+
| - id       : Long         |
| - name     : String       |
| - location : String       |
| - city     : String       |
| - seats    : List<Seat>   |
+---------------------------+
| + getId()                 |
| + getName()               |
| + getLocation()           |
| + getCity()               |
| + getSeats()              |
+---------------------------+
```

### 🕐 Show

```
+-----------------------------+
|            Show             |
+-----------------------------+
| - id        : Long          |
| - movie     : Movie         |
| - theatre   : Theatre       |
| - showTime  : LocalDateTime |
| - seats     : List<Seat>    |
+-----------------------------+
| + getId()                   |
| + getMovie()                |
| + getTheatre()              |
| + getShowTime()             |
| + getSeats()                |
+-----------------------------+
```

### 🎫 Booking

```
+---------------------------+
|          Booking          |
+---------------------------+
| - id         : Long       |
| - user       : User       |
| - show       : Show       |
| - seats      : List<Seat> |
| - totalPrice : double     |
| - status     : String     |
+---------------------------+
| + getId()                 |
| + getUser()               |
| + getShow()               |
| + getSeats()              |
| + getTotalPrice()         |
| + getStatus()             |
+---------------------------+
```

---

## 🏗️ System Architecture Diagram

```
Client (Postman / Frontend)
           |
           v
 +-------------------------+
 |      REST Controller    |  ← Handles HTTP Requests
 +-------------------------+
           |
           v
 +-------------------------+
 |      Service Layer      |  ← Business Logic
 +-------------------------+
           |
           v
 +-------------------------+
 |   Repository (JPA)      |  ← Data Access Layer
 +-------------------------+
           |
           v
 +-------------------------+
 |      MySQL Database     |  ← Persistent Storage
 +-------------------------+
```

---

## ⚙️ Setup & Installation

### Prerequisites

* Java 17+
* MySQL 8.0+
* Maven 3.8+

### Steps

**1. Clone the repository**
```bash
git clone https://github.com/xd-sani/BookMyShow.git
cd BookMyShow
```

**2. Create MySQL database**
```sql
CREATE DATABASE bookmyshow;
```

**3. Configure `application.properties`**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bookmyshow
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

**4. Run the application**
```bash
./mvnw spring-boot:run
```

Server starts at → `http://localhost:8080`

---

## 🔄 API Endpoints

### 1️⃣ Add Movie
`POST /movies`

Request Body:
```json
{
  "title": "Inception",
  "genre": "Sci-Fi",
  "language": "English",
  "duration": 148,
  "rating": 8.8
}
```
Response: `201 CREATED`

---

### 2️⃣ Get All Movies
`GET /movies`

Response: `200 OK`

---

### 3️⃣ Get Movie By ID
`GET /movies/{id}`

Example: `GET /movies/1`

Response:
* `200 OK` (if found)
* `404 NOT FOUND` (if not found)

---

### 4️⃣ Update Movie
`PUT /movies/{id}`

Request Body:
```json
{
  "title": "Inception",
  "genre": "Thriller",
  "language": "English",
  "duration": 148,
  "rating": 9.0
}
```
Response:
* `200 OK`
* `404 NOT FOUND`

---

### 5️⃣ Delete Movie
`DELETE /movies/{id}`

Example: `DELETE /movies/1`

Response:
* `204 NO CONTENT`
* `404 NOT FOUND`

---

### 6️⃣ Add Theatre
`POST /theatres`

Request Body:
```json
{
  "name": "PVR Cinemas",
  "location": "Salt Lake",
  "city": "Kolkata"
}
```
Response: `201 CREATED`

---

### 7️⃣ Create Show
`POST /shows`

Request Body:
```json
{
  "movieId": 1,
  "theatreId": 1,
  "showTime": "2025-08-15T18:30:00"
}
```
Response: `201 CREATED`

---

### 8️⃣ Book Tickets
`POST /bookings`

Request Body:
```json
{
  "userId": 1,
  "showId": 1,
  "seatIds": [101, 102, 103]
}
```
Response: `201 CREATED`

---

### 9️⃣ Get Booking By ID
`GET /bookings/{id}`

Response:
* `200 OK`
* `404 NOT FOUND`

---

### 🔟 Register User
`POST /users/register`

Request Body:
```json
{
  "name": "Sani Khan",
  "email": "sani@example.com",
  "phone": "9876543210"
}
```
Response: `201 CREATED`

---

## 📊 HTTP Status Codes Used

| Code | Meaning |
|---|---|
| `200` | OK – Success |
| `201` | Created – Resource created |
| `204` | No Content – Deleted successfully |
| `400` | Bad Request – Validation failed |
| `404` | Not Found – Resource missing |
| `500` | Internal Server Error |

---

## ⚠️ Important Notes

* `spring.jpa.hibernate.ddl-auto=update` auto-creates tables from entities
* Data **persists** across restarts (MySQL)
* No authentication added yet
* Validation via `@Valid` and `@NotBlank` / `@NotNull`

---

## 🧠 Learning Outcomes

After completing this project, you understand:

* ✔️ How to build a layered Spring Boot REST API
* ✔️ How JPA entities and relationships work (`@OneToMany`, `@ManyToOne`)
* ✔️ How to connect Spring Boot to MySQL
* ✔️ Difference between `PUT` (full update) and `PATCH` (partial update)
* ✔️ How `@PathVariable` and `@RequestBody` work
* ✔️ How `ResponseEntity` controls HTTP responses
* ✔️ How to use Postman for API testing
* ✔️ How Lombok reduces boilerplate code

---

## 🔮 Future Improvements

* Add Spring Security (JWT Authentication)
* Add Seat Locking (concurrency handling)
* Add Payment Gateway Integration
* Add DTO Layer (MapStruct)
* Add Global Exception Handling (`@ControllerAdvice`)
* Add Swagger / OpenAPI Documentation
* Add Docker Support
* Add Unit Tests (JUnit + Mockito)

---

## 👨‍💻 Author

**MD SANI KHAN**
Java Developer | CSE – 3rd Year
