# EventPass — Event Ticket Booking System

A full-stack Event Ticket Booking System built using **Test-Driven Development (TDD)** principles. It supports JWT-based authentication, role-based access control (`ADMIN` and `USER`), dynamic multi-filter event search, atomic ticket booking, and booking cancellation.

> **Tech Stack Note:** Built using **Java 21 + Spring Boot + Spring Data JPA + MySQL** on the backend (as permitted via assessment email clarification) and **React + Vite + Tailwind CSS** on the frontend.

---
## Live Demo
- **Live Application:** https://event-ticket-booking-system-incubyte.netlify.app
- **Demo Admin Credentials:** `admin@eventbooking.com` / `admin123`
---

## Features & Business Rules

- **Authentication & RBAC:** Secure user registration and login using BCrypt password hashing and stateless JWT tokens (`USER` and `ADMIN` roles).
- **Event Management (Admin Only):** Create, update, and delete events with unique `eventCode` enforcement, plus seat inventory management (`POST /api/events/{id}/add-seats`).
- **Upcoming Events & Search:** Displays upcoming events (`dateTime > now`) and supports dynamic filtering by name, venue, category, date range, and price range.
- **Transactional Ticket Booking:** Enforces ticket bounds (`1 <= tickets <= seatsAvailable`), blocks past events, snapshots total price at booking time, and deducts available seats atomically.
- **My Bookings & Cancellation:** Users can view their booking history and cancel confirmed bookings before an event starts, restoring seats back to the event and preventing duplicate cancellations.

---

## API Endpoints

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register a new user (`USER` role) |
| `POST` | `/api/auth/login` | Public | Authenticate user and return JWT |
| `GET` | `/api/events` | Authenticated | List all upcoming events |
| `GET` | `/api/events/search` | Authenticated | Filter events by name, venue, category, date, or price |
| `POST` | `/api/events` | Admin Only | Create a new event (unique `eventCode`) |
| `PUT` | `/api/events/{id}` | Admin Only | Update event details |
| `DELETE` | `/api/events/{id}` | Admin Only | Delete an event |
| `POST` | `/api/events/{id}/add-seats` | Admin Only | Increase available seats for an event |
| `POST` | `/api/events/{id}/book` | Authenticated | Book tickets and deduct available seats |
| `GET` | `/api/bookings/me` | Authenticated | View logged-in user's bookings |
| `POST` | `/api/bookings/{id}/cancel` | Authenticated | Cancel own booking before event starts and restore seats |

---

## Local Setup & Run Instructions

### Prerequisites
- Java 21 & Maven 3.9+
- MySQL 8.0+
- Node.js 18+ & npm

### 1. Run Backend (Spring Boot + MySQL)
```powershell
cd backend\event-ticket-booking
\$env:DB_USERNAME="root"
\$env:DB_PASSWORD="your_mysql_password"
mvn spring-boot:run
```
- Backend starts at `http://localhost:8080`.
- On startup, a default Admin user (`admin@eventbooking.com` / `admin123`) and sample upcoming events are seeded automatically.

### 2. Run Frontend (React + Tailwind CSS)
```powershell
cd Frontend
npm install
npm run dev
```
- Frontend starts at `http://localhost:5173`.

---

## Test Report

### Backend Unit & Controller Tests (`JUnit 5 + Mockito + MockMvc`)
```powershell
cd backend\event-ticket-booking
mvn clean test
```
- **Result:** `Tests run: 29, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).
- Covers `AuthServiceTest` (9), `AuthControllerTest` (2), `EventServiceTest` (6), `EventControllerTest` (3), `BookingServiceTest` (5), `BookingControllerTest` (3), and application context load (1).

### Frontend Tests (`Vitest + React Testing Library`)
```powershell
cd Frontend
npx vitest run
```
- **Result:** `Test Files 1 passed (1), Tests 2 passed (2)` — verifies unauthenticated redirect to Login and public navigation links.

---

## Screenshots

### 1. Login & Authentication
![Login Page](screenshots/login.png)

### 2. Admin Event Management Panel
![Admin Panel](screenshots/admin-panel.png)

### 3. User Events Dashboard & Search Filters
![User Dashboard](screenshots/user-dashboard.png)

### 4. Ticket Booking Modal
![Booking Modal](screenshots/booking-modal.png)

### 5. My Bookings & Cancellation
![My Bookings](screenshots/my-bookings.png)

### 6. Automated Test Suite Report
![Test Report](screenshots/test-report.png)

---

## My AI Usage

### AI Tools Used
- **Google Gemini** and **ChatGPT** were used as pair-programming assistants throughout development.

### How I Used AI
- **Test-Driven Development (TDD):** Used AI to draft failing JUnit 5 and MockMvc test cases first (`Red` phase) for registration validation, unique event codes, ticket boundary checks, and booking cancellation rules before writing implementation code (`Green` phase).
- **Backend & Security Architecture:** Assisted in structuring stateless JWT authentication filters, role-based endpoint security (`@PreAuthorize`), dynamic JPA Specifications for multi-parameter event search, and global exception handling.
- **Frontend Scaffolding:** Accelerated building responsive React + Tailwind CSS views (`EventsDashboard`, `MyBookingsPage`, `AdminDashboard`) and Axios JWT interceptors.
- **Debugging:** Helped troubleshoot Spring Boot 4 Jackson module compatibility, standalone H2 test datasource configuration, and repository restructuring.

### Reflection on Impact
Following a strict Red-Green-Refactor workflow alongside AI tools kept development fast while ensuring every business rule was backed by automated tests. Reviewing and adapting AI-generated snippets rather than blindly copying them improved code clarity and confidence across the full stack.
