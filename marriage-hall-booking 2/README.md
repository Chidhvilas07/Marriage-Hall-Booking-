# Marriage Hall Booking Management System

A full-stack web application to manage marriage hall reservations. Staff can create, view, edit and cancel bookings, prevent double bookings, and filter bookings with reports by date, capacity and status.

**Stack:** HTML5 · CSS3 · Bootstrap 5 · JavaScript (fetch API) · Spring Boot 3 · Spring Data JPA · MySQL

---

## 1. About the Project

The **Marriage Hall Booking Management System** helps a marriage hall manage its reservations in one place. It replaces paper registers and scattered notes with a simple, reliable digital system.

Staff can record each booking with the customer name, hall, event date, guest capacity, rent and booking status, then view, edit or cancel it at any time. The system stops two bookings for the same hall on the same date, so double bookings cannot happen. A cancelled booking frees the date for someone else.

Report filters find bookings by **event date range**, **minimum guest capacity** and **booking status**. A dashboard shows total bookings, confirmed and pending counts, and confirmed revenue.

The frontend uses HTML5, CSS3, Bootstrap 5 and JavaScript and talks to a Spring Boot REST API through the fetch API. The backend follows a layered design (Controller, Service, Repository, Database) and stores data in MySQL using Spring Data JPA. Input is validated in the browser and on the server, and errors come back as clear JSON messages.

---

## 2. Features

| Module | Description |
|--------|-------------|
| Booking CRUD | Add, view, edit and cancel (delete) bookings |
| Double-booking check | Same hall on the same date is rejected unless the earlier booking is `CANCELLED` |
| Reports | Filter by **event date range**, **minimum capacity**, **booking status** |
| Validation | Client side (HTML + JS) and server side (DTO, entity, service) |
| Error handling | Structured JSON errors with field-level messages |
| Dashboard | Total, confirmed and pending bookings, confirmed revenue |
| UI extras | Quick search, sort by date, status badges, toast alerts, delete confirmation, responsive layout |
| Demo data | Sample bookings inserted on first run (can be switched off) |

---

## 3. Technologies Used

| Layer | Technology |
|-------|-----------|
| Frontend | HTML5, CSS3, Bootstrap 5, Bootstrap Icons, JavaScript (async/await, fetch, URLSearchParams) |
| Backend | Java 17+, Spring Boot 3, Spring Web, Spring Data JPA, Bean Validation |
| Database | MySQL 8 |
| Build tool | Maven |

---

## 4. Architecture

```
Browser (Bootstrap 5 + JS)
        |  fetch() JSON over HTTP
        v
Controller   MarriageHallController        REST endpoints, HTTP status codes
        v
Service      MarriageHallService / Impl    business rules, validation, double-booking check
        v
Repository   MarriageHallRepository        Spring Data JPA derived + JPQL queries
        v
MySQL        MarriageHallBookings table
```

### Database table: `MarriageHallBookings`

| Column | Type | Rule |
|--------|------|------|
| BookingID | INT, PK, auto increment | generated |
| CustomerName | VARCHAR(100) | required |
| HallName | VARCHAR(100) | required |
| EventDate | DATE | must be a future date |
| HallCapacity | INT | must be greater than 50 |
| RentAmount | DECIMAL(10,2) | must be greater than 0 |
| BookingStatus | VARCHAR(20) | `CONFIRMED`, `PENDING` or `CANCELLED` |

---

## 5. Project Structure

```
marriage-hall-booking/
├── pom.xml
├── README.md
├── sql/schema.sql                      optional manual schema
├── docs/
│   ├── VIVA_NOTES.md
│   └── screenshots/                    add your screenshots here
└── src/main/
    ├── java/com/marriagehall/
    │   ├── MarriageHallApplication.java
    │   ├── controller/                 REST controller
    │   ├── service/ (+ impl/)          business logic
    │   ├── repository/                 JPA repository
    │   ├── entity/                     JPA entity
    │   ├── dto/                        request/response objects
    │   ├── exception/                  custom exceptions + global handler
    │   └── config/                     demo data loader
    └── resources/
        ├── application.properties
        └── static/
            ├── index.html
            ├── css/style.css
            └── js/app.js
```

---

## 6. How to Run

### Prerequisites
- Java 17 or higher
- Maven 3.8+
- MySQL 8 running locally

### Steps

1. **Clone the repository**
   ```bash
   git clone <your-repo-url>
   cd marriage-hall-booking
   ```

2. **Configure the database** in `src/main/resources/application.properties`
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/marriage_hall_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
   spring.datasource.username=root
   spring.datasource.password=your_mysql_password
   ```
   The database and table are created automatically on first run.

3. **Start the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Open the app** at **http://localhost:8080**

### Common problems

| Error | Fix |
|-------|-----|
| `Public Key Retrieval is not allowed` | Add `allowPublicKeyRetrieval=true` to the JDBC URL |
| `Access denied for user 'root'` | Password in `application.properties` is wrong |
| `You must reset your password using ALTER USER` | Run `ALTER USER 'root'@'localhost' IDENTIFIED BY 'your_password';` in MySQL |
| Port 8080 already in use | Change `server.port` in `application.properties` |

---

## 7. REST API

Base path: `/api/v1/hall-bookings`

| Operation | Method | Endpoint | Input | Success |
|-----------|--------|----------|-------|---------|
| Add booking | POST | `/` | JSON body | 201 Created |
| List all | GET | `/` | none | 200 OK |
| Get by ID | GET | `/{id}` | path id | 200 OK |
| Update | PUT | `/{id}` | path id + JSON body | 200 OK |
| Cancel / delete | DELETE | `/{id}` | path id | 204 No Content |
| Report: by dates | GET | `/reports/dates?start=yyyy-MM-dd&end=yyyy-MM-dd` | query | 200 OK |
| Report: by capacity | GET | `/reports/capacity?minCapacity=400` | query | 200 OK |
| Report: by status | GET | `/reports/status?status=CONFIRMED` | query | 200 OK |
| Dashboard summary | GET | `/reports/summary` | none | 200 OK |

**Error codes:** `400` validation, bad input or double booking · `404` booking not found

### Sample request

```http
POST /api/v1/hall-bookings
Content-Type: application/json

{
  "customerName": "Ravi & Priya Sharma",
  "hallName": "Royal Palace Hall",
  "eventDate": "2027-02-14",
  "hallCapacity": 500,
  "rentAmount": 150000.00,
  "bookingStatus": "CONFIRMED"
}
```

### Sample error response

```json
{
  "timestamp": "2026-12-01T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fieldErrors": {
    "hallCapacity": "Hall capacity must be greater than 50"
  }
}
```

---

## 8. Validation Rules

| Field | Client side | Server side |
|-------|-------------|-------------|
| CustomerName, HallName | required, max 100 chars | `@NotBlank`, `@Size` |
| EventDate | required, future date only | `@NotNull`, `@Future` |
| HallCapacity | required, minimum 51 | `@NotNull`, `@Min(51)` |
| RentAmount | required, greater than 0 | `@DecimalMin(exclusive 0)`, `@Digits` |
| BookingStatus | dropdown | `@Pattern` (CONFIRMED / PENDING / CANCELLED) |
| Hall + Date | n/a | double-booking check in service layer |

---

## 9. Screenshots

![Dashboard](
<img width="1512" height="982" alt="Screenshot 2026-12-01 at 10 29 26 AM" src="https://github.com/user-attachments/assets/b1ce68df-b6e1-45d2-99e3-95c0ca7361b3" />

)
![Add Booking](
<img width="1512" height="982" alt="Screenshot 2026-12-01 at 10 29 13 AM" src="https://github.com/user-attachments/assets/f97e3ffd-e1de-4733-a9a5-dc42c177ecda" />

)
![abmin](
<img width="1512" height="982" alt="Screenshot 2026-12-01 at 10 29 02 AM" src="https://github.com/user-attachments/assets/ed5694ad-17d0-4d59-b0b7-f2fc0f9d7d4b" />

)



---

## 10. Future Enhancements

- User login with roles (admin / staff)
- Payment and advance tracking
- Calendar view of bookings
- Email or SMS confirmation to customers
- Pagination for large booking lists

---

## 11. Author

| | |
|--|--|
| Name | _your name_ |
| USN | _your USN_ |
| Semester / Section | _your semester and section_ |
| College | Alva's Institute of Engineering and Technology, Mijar, Moodbidri |
| Department | Computer Science and Engineering |
