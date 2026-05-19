# Online Movie Ticket Reservation Platform
## SE1020 - Object Oriented Programming Assignment

A Java Spring Boot web application for online movie ticket reservation.

## 🚀 How to Run

1. Open project in **IntelliJ IDEA**
2. Make sure **Java 17** and **Maven** are installed
3. Run `MovieBookingApplication.java`
4. Open browser → `http://localhost:8080`

## 🔑 Demo Login Credentials

| Role | Email | Password |
|------|-------|----------|
| Customer | kasun@gmail.com | pass123 |
| Admin | admin@cinema.lk | admin123 |

## 📁 Project Structure

```
src/main/java/com/moviebooking/
├── MovieBookingApplication.java     ← Main entry point
├── controller/                      ← HTTP request handlers
├── model/                           ← OOP class hierarchy
├── service/                         ← Business logic
└── util/FileHandler.java            ← File I/O operations

src/main/resources/
├── templates/                       ← Thymeleaf HTML pages
├── static/css/style.css             ← Main stylesheet
├── static/js/main.js                ← Client-side JS
└── application.properties           ← App configuration

data/                                ← Text file storage
├── users.txt
├── movies.txt
├── showtimes.txt
├── seats.txt
├── bookings.txt
├── payments.txt
├── tickets.txt
└── reviews.txt
```

## 🧱 OOP Concepts Demonstrated

- **Encapsulation**: All model fields are private with getters/setters
- **Inheritance**: Customer/AdminUser ← User | CardPayment/CashPayment/OnlinePayment ← Payment
- **Polymorphism**: Overridden methods like `processPayment()`, `displayDetails()`, `calculateTicketPrice()`
- **Abstraction**: FileHandler hides file I/O details; service layer hides business logic

## 👨‍💻 Technology Stack

- Java 17, Spring Boot 3.2, Maven
- Thymeleaf (server-side rendering)
- Bootstrap 5, HTML/CSS/JavaScript
- File read/write using .txt files (no database)
