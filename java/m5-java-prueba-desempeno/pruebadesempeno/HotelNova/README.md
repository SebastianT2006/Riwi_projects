# HotelNova

HotelNova is a hotel management system for rooms, guests, bookings, and users.
The project has role access controls, booking business rules, and a view that can use console or Swing.

---

## Main features

- Room management: create, view, and check availability.
- Guest management: add, update, and search guests.
- Booking management: create, update, and cancel bookings.
- User management: login and roles `ADMIN` / `RECEPTIONIST`.
- Business rules: date validation, room availability, and booking time limits.
- CSV export and application logs.

---

## Tech stack

- Java 17
- Maven
- MySQL / PostgreSQL (driver included)
- JUnit 5 + Mockito
- jBCrypt for password hashing

---

## Requirements

- JDK 17+
- Maven 3.8+
- MySQL or PostgreSQL database
- Git (optional to clone the repo)

---

## Configuration

### 1. Set database connection

Edit `src/main/resources/config.properties` to set your database connection:

```properties
# ── Database connection ──────────────────────────────────────────
db.url=jdbc:mysql://localhost:3306/hotelnova?useSSL=false&serverTimezone=UTC
db.user=YOUR_USER
db.password=YOUR_PASSWORD
db.driver=com.mysql.cj.jdbc.Driver

# ── Application settings ─────────────────────────────────────────
app.name=HotelNova - Hotel Management System
view.type=swing

# ── Business rules ───────────────────────────────────────────────
# Tax rate (e.g. 0.19 = 19%)
tax.rate=0.19
booking.max.days=30
csv.export.dir=exports/
log.file=logs/app.log
```

### 2. Choose the view mode

- `view.type=swing` for the GUI.
- `view.type=console` for console mode.

---

## Build and run

From the `HotelNova` folder run:

```bash
mvn clean package
java -jar target/HotelNova-1.0.0.jar
```

If you want to run with Maven directly:

```bash
mvn exec:java -Dexec.mainClass="com.hotelnova.Main"
```

---

## Default credentials

| Username     | Password | Role          |
|--------------|----------|---------------|
| admin        | admin123 | ADMIN         |
| reception01  | rec123   | RECEPTIONIST  |

---

## Project structure

```text
HotelNova/
├── src/
│   ├── main/
│   │   ├── java/com/hotelnova/
│   │   │   ├── Main.java
│   │   │   ├── config/
│   │   │   │   └── AppConfig.java
│   │   │   ├── controller/
│   │   │   ├── dao/
│   │   │   ├── dao/impl/
│   │   │   ├── db/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   │   ├── entity/
│   │   │   │   └── enums/
│   │   │   ├── service/
│   │   │   ├── service/impl/
│   │   │   ├── util/
│   │   │   └── view/
│   │   └── resources/
│   │       ├── config.properties
│   │       └── schema.sql
│   └── test/
│       └── java/com/hotelnova/service/
│           └── BookingServiceTest.java
└── pom.xml
```

---

## Class diagram

![Class diagram](img/hotelnova_class_diagram_detailed.svg)

---

## Note

Make sure you create the database and run the schema before starting the app. If you use MySQL, update `db.url`, `db.user` and `db.password` in `src/main/resources/config.properties`.


