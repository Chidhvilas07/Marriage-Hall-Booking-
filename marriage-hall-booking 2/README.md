# Marriage Hall Booking Management System

Spring Boot 3 (Java 17) REST API + MySQL, with a Bootstrap 5 / vanilla JavaScript front end served from `src/main/resources/static/`.

## Run
1. Install Java 17+, Maven and MySQL.
2. Edit `src/main/resources/application.properties` (or set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`). The database `marriage_hall_db` and table `MarriageHallBookings` are created automatically.
3. `mvn spring-boot:run`
4. Open http://localhost:8080

## Database script
`database/marriage_hall_db.sql` creates the database, tables and sample data. Run it in MySQL Workbench (optional: the app also creates the tables itself).

## Architecture
Controller → Service (interface + impl) → Spring Data JPA Repository → MySQL table `MarriageHallBookings`.

## Table `MarriageHallBookings`
| Column | Type |
|---|---|
| BookingID | INT, PK, AUTO_INCREMENT |
| CustomerName | VARCHAR(100) NOT NULL |
| HallName | VARCHAR(100) NOT NULL |
| EventDate | DATE NOT NULL |
| HallCapacity | INT NOT NULL |
| RentAmount | DECIMAL(10,2) NOT NULL |
| BookingStatus | VARCHAR(20) NOT NULL |

## API (base `/api/v1/hallbookings`, alias `/api/v1/hall-bookings`)
| Operation | Method & path | Body / query | Success |
|---|---|---|---|
| HallBookAdd | POST `/` | HallBookingDTO | 201 |
| HallBookDisplay | GET `/` | – | 200 |
| HallBookGetId | GET `/{id}` | – | 200 |
| HallBookUpdate | PUT `/{id}` | HallBookingDTO | 200 |
| HallBookCancel | DELETE `/{id}` | – | 204 |
| Rep: Dates | GET `/reports/dates` | `start`, `end` (yyyy-MM-dd) | 200 |
| Rep: Capacity | GET `/reports/capacity` | `minCapacity` | 200 |
| Rep: Status | GET `/reports/status` | `status` | 200 |
| Rep: Summary (extra) | GET `/reports/summary` | – | 200 |

Errors: 400 (validation / bad parameter, with `fieldErrors`), 404 (id not found), 409 (hall already booked that day), 500.

## Validation rules
Event date in the future · capacity > 50 · rent > 0 · status CONFIRMED / PENDING / CANCELLED · customer and hall names required · no double booking of the same hall on the same date (cancelled bookings are ignored).

## Sample JSON
```json
{ "customerName": "Anita Rao", "hallName": "Grand Orchid", "eventDate": "2027-02-14",
  "hallCapacity": 400, "rentAmount": 150000.00, "bookingStatus": "CONFIRMED" }
```

## Marketplace (Airbnb-style)
- `index.html`: guests browse and search halls (city, date availability, guests, budget), open a hall and book instantly. Hosts use **List your hall** to publish a hall.
- `admin.html`: the booking management screen (full CRUD, reports, summary).
- Sample halls are added automatically on the first start (`DataSeeder`).

Hall API (`/api/v1/halls`): `GET /` (filters: `city`, `minCapacity`, `maxPrice`, `keyword`, `date`), `GET /cities`, `GET /{id}`, `POST /`, `PUT /{id}`, `DELETE /{id}`, `GET /{id}/booked-dates`, `POST /{id}/book` (name, phone, eventDate, guests; creates a CONFIRMED booking).

## Screenshots to submit
Add live screenshots of the UI, a report result and the MySQL table in a `screenshots/` folder.
