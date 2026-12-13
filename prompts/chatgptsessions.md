Event Ticket Booking System Incubyte Assessment(3).pdf
PDF

this is a assesment i have to make  read the assesment and give me the must follow rules and condition i have to follow my tech stack is reactjs and java springboot and mysql for database and i have to follow must Tdd..so plan my project architecture in efficient  way

your selected stack:

Frontend

Approved
React.js + HTML5 + CSS3 + Tailwind CSS

Backend

Needs clarification
Java + Spring Boot

Database

Suitable
MySQL

Testing

JUnit 5 + Mockito + Spring Boot Test + MockMvc

Development approach

Strict TDD: Red → Green → Refactor

1. First, one important issue with your tech stack
Must resolve before development
Page 1 of the assessment explicitly lists these backend technology choices:

Node.js / TypeScript (Express or NestJS)

Python (Django or FastAPI)

Ruby (Rails)

Java Spring Boot is not listed as an approved backend option.

React is allowed, and MySQL is a reasonable persistent database choice. However, Java Spring Boot is outside the explicitly listed backend choices.

My recommendation: Ask Incubyte whether Java Spring Boot is acceptable before proceeding. Don't assume that using a different backend technology will be accepted.

If they approve Java, the architecture below is what I recommend. 
Event Ticket Booking System Incubyte Assessment(3).pdf

2. Must-follow assessment rules
These are the requirements you should treat as your checklist.

A. Authentication
User registration.

User login.

JWT-based authentication.

Secure protected API endpoints.

Support Admin and regular User roles.

B. Event management
Admin can create events.

Users can view upcoming events.

Users can search events.

Search must support:

Event name

Venue

Category

Date range

Price range

Admin can update events.

Admin can delete events.

Admin can add seats to existing events.

C. Ticket booking
User can book multiple tickets.

Tickets must be whole numbers.

Minimum booking quantity is 1.

Booking quantity cannot exceed available seats.

Past events cannot be booked.

Available seats must decrease after successful booking.

Invalid booking must not change available seats.

D. Cancellation
Only the booking owner can cancel.

Cancellation is allowed only before the event starts.

Cancelled booking must return tickets to available seats.

Booking cannot be cancelled twice.

Booking status must change to CANCELLED.

E. Booking records
Every successful booking must store:

Booking ID

User ID

Event ID

Number of tickets

Total price

Booking date and time

Status: CONFIRMED or CANCELLED

Importantly, total price must be calculated using the ticket price at the time of booking.

Event Ticket Booking System Incubyte Assessment(3).pdf
3. Recommended project architecture
I recommend a Layered Architecture with clear separation of responsibilities.

Don't make a complicated microservices project. A modular Spring Boot monolith is sufficient.

Event Ticket Booking System
React.js Frontend

Pages · Components · Hooks · API services

REST API / JSON / JWT

Spring Boot Backend

Controllers · Services · Repositories · Security

MySQL Database

Users · Events · Bookings

Backend folder structure
backend/
 └── src/main/java/com/incubyte/eventbooking/
      ├── config/
      │    ├── SecurityConfig.java
      │    └── JwtConfig.java
      │
      ├── security/
      │    ├── JwtFilter.java
      │    └── JwtService.java
      │
      ├── auth/
      │    ├── AuthController.java
      │    ├── AuthService.java
      │    └── dto/
      │
      ├── user/
      │    ├── User.java
      │    ├── UserRepository.java
      │    └── Role.java
      │
      ├── event/
      │    ├── Event.java
      │    ├── EventController.java
      │    ├── EventService.java
      │    ├── EventRepository.java
      │    └── dto/
      │
      ├── booking/
      │    ├── Booking.java
      │    ├── BookingController.java
      │    ├── BookingService.java
      │    ├── BookingRepository.java
      │    └── dto/
      │
      ├── exception/
      │    ├── GlobalExceptionHandler.java
      │    └── CustomExceptions.java
      │
      └── EventBookingApplication.java
Why this structure?

Controller handles HTTP requests.

Service contains business rules.

Repository handles database operations.

Entity represents database records.

DTO handles API request and response data.

Security handles authentication and authorization.

Keep business logic inside the service layer, not inside controllers.

4. Database architecture (MySQL)
I recommend starting with just three main tables.

Table 1: users
Column

Type

Purpose

id

BIGINT

Primary key

name

VARCHAR

User name

email

VARCHAR

Unique email

password

VARCHAR

Hashed password

role

ENUM

USER / ADMIN

created_at

DATETIME

Registration time

Table 2: events
Column

Type

Purpose

id

BIGINT

Primary key

event_code

VARCHAR

Unique event code

name

VARCHAR

Event name

venue

VARCHAR

Event location

category

VARCHAR

Event category

event_datetime

DATETIME

Event start

ticket_price

DECIMAL(10,2)

Ticket price

available_seats

INT

Remaining seats

created_at

DATETIME

Creation time

Add a UNIQUE constraint to event_code.

Table 3: bookings
Column

Type

Purpose

id

BIGINT

Primary key

user_id

BIGINT

Foreign key

event_id

BIGINT

Foreign key

tickets

INT

Number of tickets

total_price

DECIMAL(10,2)

Price snapshot

booking_datetime

DATETIME

Booking time

status

ENUM

CONFIRMED / CANCELLED

Relationships:

USERS

One user → Many bookings

BOOKINGS

Many bookings → One event

EVENTS

One important design decision: Do not store only the current event price in a booking. Store total_price separately so historical bookings remain correct even if the admin changes the event price later.

5. API architecture
Keep the API routes aligned with the assessment.

Method

Endpoint

Access

POST

/api/auth/register

Public

POST

/api/auth/login

Public

POST

/api/events

Admin

GET

/api/events

Authenticated

GET

/api/events/search

Authenticated

PUT

/api/events/{id}

Admin

DELETE

/api/events/{id}

Admin

POST

/api/events/{id}/book

Authenticated

POST

/api/events/{id}/add-seats

Admin

GET

/api/bookings/me

Authenticated

POST

/api/bookings/{id}/cancel

Booking owner

Use these exact route patterns rather than inventing a completely different API design.

Important request examples
Book tickets

{
  "tickets": 2
}

Add seats

{
  "seats": 50
}

Registration

{
  "name": "Raj",
  "email": "raj@example.com",
  "password": "password123"
}

Booking response

{
  "bookingId": 101,
  "eventId": 10,
  "tickets": 2,
  "totalPrice": 1000,
  "status": "CONFIRMED"
}

6. Most important: TDD implementation strategy
Highest priority
The assessment explicitly expects a visible Red-Green-Refactor pattern in your commit history, particularly for backend logic.

Don't write the entire application first and tests afterwards.

Follow this workflow for every feature:

RED
Write a failing test

Write a test for expected behaviour. Run it and confirm that it fails.
GREEN
Write minimum implementation

Write only enough production code to make the test pass.
REFACTOR
Improve code quality

Remove duplication, improve naming and structure, then run tests again.
Recommended testing tools
Tool

Purpose

JUnit 5

Unit testing

Mockito

Mock dependencies

Spring Boot Test

Integration testing

MockMvc

REST API testing

Testcontainers

MySQL integration tests

JaCoCo

Test coverage report

TDD order: Follow this sequence
Don't start with frontend. First establish the backend business rules and tests.

Phase 1 — Authentication

Start here

Registration with valid details

Reject duplicate email

Reject invalid registration data

Password stored as hash

Login with valid credentials

Reject invalid credentials

JWT authentication

Admin versus User authorization
Phase 2 — Event management


Create event as Admin

Reject creation by User

Reject duplicate event code

Update event

Reject duplicate event code during update

Delete event

List upcoming events

Search by name and venue

Search by category

Search by date range

Search by price range
Phase 3 — Ticket booking

Critical business logic

Book one ticket

Book multiple tickets

Reject zero tickets

Reject negative tickets

Reject decimal ticket quantities

Reject booking beyond available seats

Reject past events

Decrease available seats

Calculate correct total price

Store booking record
Phase 4 — Booking cancellation


Cancel own booking

Reject cancellation by another user

Reject cancellation after event starts

Reject duplicate cancellation

Restore available seats

Update booking status
Phase 5 — Additional event functionality


Admin adds seats

Reject invalid seat quantities

Reject non-admin seat addition
Phase 6 — Frontend


Registration

Login

Upcoming events dashboard

Search and filters

Booking functionality

My Bookings

Cancellation

Admin dashboard

Responsive design
Example: How to implement booking using TDD
This is the most important business operation in your project.

First write a test:

@Test
void shouldBookTicketsAndDecreaseSeats() {

    Event event = new Event();
    event.setAvailableSeats(10);
    event.setTicketPrice(
        new BigDecimal("500.00")
    );

    // Arrange: save event and user

    // Act: book 2 tickets

    // Assert:
    assertEquals(8, event.getAvailableSeats());

    // Booking total should be 1000
}

This test describes expected behaviour. Initially it should fail.

Then implement your service method.

@Transactional
public Booking bookTickets(
    Long eventId,
    Integer tickets,
    User user
) {
    // 1. Validate ticket quantity
    // 2. Find event
    // 3. Check event date
    // 4. Check seat availability
    // 5. Calculate total price
    // 6. Decrease available seats
    // 7. Save booking
    // 8. Return booking
}

Run the test again. Make it pass, then refactor.

Important improvement for real booking safety: Don't rely only on reading the available seat count and then updating it. Two users could book simultaneously. Use an atomic conditional database update, such as:

UPDATE events
SET available_seats = available_seats - :tickets
WHERE id = :eventId
AND available_seats >= :tickets;

Check that exactly one row was updated. Execute the update and booking creation in the same database transaction. Also check the event start time before booking.

For cancellation, use a transaction and ensure only a CONFIRMED booking owned by the authenticated user can be changed to CANCELLED. Restore seats exactly once.

This protects you against overselling and duplicate cancellation.

7. React frontend architecture
Keep frontend simple and component-based.

frontend/
 └── src/
      ├── components/
      │    ├── Navbar.jsx
      │    ├── EventCard.jsx
      │    ├── SearchBar.jsx
      │    ├── ProtectedRoute.jsx
      │    └── Loading.jsx
      │
      ├── pages/
      │    ├── Login.jsx
      │    ├── Register.jsx
      │    ├── Home.jsx
      │    ├── EventDetails.jsx
      │    ├── MyBookings.jsx
      │    └── AdminDashboard.jsx
      │
      ├── services/
      │    ├── api.js
      │    ├── authService.js
      │    ├── eventService.js
      │    └── bookingService.js
      │
      ├── context/
      │    └── AuthContext.jsx
      │
      ├── hooks/
      │    └── useAuth.js
      │
      ├── routes/
      │    └── AppRoutes.jsx
      │
      ├── App.jsx
      └── main.jsx
Recommended UI pages
Event Dashboard designs, themes, templates and downloadable graphic elements on Dribbble
1. Events dashboard

Upcoming events, search, filters

Creating a Modern Sliding Login and Sign-Up Form with HTML, CSS, and JavaScript | by Parthasarathi A S | Medium
2. Authentication

Login and registration

Widget
3. Booking page

Ticket quantity and confirmation

Myday | Devpost
4. My bookings

Booking history and cancellation

My suggestion: Use Axios for API communication and React Router for navigation. Keep API calls separate from UI components.

Also, the frontend's disabled Book button must reflect sold-out or already-started events, but the backend must independently enforce those restrictions.

8. Git and commit strategy
This is extremely important for Incubyte.

They specifically want to see your development journey through Git commits.

Start a fresh repository. The first commit must be dated after you received this assessment.

Suggested commit sequence:

Commit

Description

1

chore: initialize project structure

2

test: add user registration tests

3

feat: implement user registration

4

test: add authentication tests

5

feat: implement JWT authentication

6

test: add event management tests

7

feat: implement event management

8

test: add ticket booking tests

9

feat: implement ticket booking

10

test: add booking cancellation tests

11

feat: implement booking cancellation

12

feat: implement React application

13

test: add integration tests

14

docs: add project documentation

These are suggested milestones, not a requirement to combine everything into exactly 14 commits.

Important: AI usage policy
The assessment explicitly requires:

Add an AI co-author trailer to every commit where AI was used.

Add a My AI Usage section in README.

Explain which AI tools you used.

Explain how you used them.

Reflect on how AI affected your workflow.

Preserve complete AI chat histories in the root prompts/ folder.

The chat histories must be exported or saved exactly as they are. Do not summarize or edit them. If a tool cannot export its history, save the complete conversation in a file named for that tool.

Example:

event-ticket-booking/
│
├── backend/
├── frontend/
├── prompts/
│    ├── ChatGPT-session-1.md
│    ├── ChatGPT-session-2.md
│    └── ChatGPT-session-3.md
│
├── screenshots/
├── README.md
└── .gitignore
For AI-assisted commits, follow their specified co-author trailer format, using the actual AI tool identity and appropriate email rather than inventing one.

Event Ticket Booking System Incubyte Assessment(3).pdf
9. Final submission checklist
According to pages 3–4, these deliverables are mandatory:


Fresh Git repository.

Public GitHub repository link or Git bundle.

Comprehensive README.

Backend and frontend setup instructions.

Screenshots of the application.

Mandatory My AI Usage section.

Test report showing test results.

Complete AI chat history inside prompts/.

First commit after receiving the assessment.

No copied code from other repositories.
Deployment is optional and can earn additional brownie points.

Event Ticket Booking System Incubyte Assessment(3).pdf
10. My recommended development timeline
Don't rush into designing the frontend. First prove that your backend business rules work.

Stage

Work

Day 1

Project setup, database, TDD setup

Day 2

Authentication and JWT

Day 3

Event management and search

Day 4

Ticket booking and concurrency

Day 5

Cancellation and seat management

Day 6

React frontend

Day 7

Integration testing and bug fixing

Day 8

README, screenshots, test report

Adjust this based on your available time. Quality and meaningful tests are more important than finishing quickly.

11. Five mistakes you must avoid
Writing implementation before tests: This defeats the assessment's TDD requirement.

Using an in-memory database as your main database: The assessment explicitly rejects this. Use persistent MySQL.

Ignoring simultaneous bookings: This can cause overselling.

Allowing users to cancel someone else's booking: Always validate ownership on the backend.

Ignoring AI transparency: Missing AI chat history or AI co-author information could put your submission at risk.

12. Let's finalize your architecture before coding
There is one decision we need to settle first: Java Spring Boot is not among the backend technologies listed in the assessment.

1. Which backend are you proceeding with?


Java + Spring Boot (my preferred stack, pending approval)

NestJS + TypeScript (listed in assessment)
2. TDD approach


Strict Red → Green → Refactor for every feature

Strict TDD for backend, frontend tests alongside UI
3. Available development time


5 days

8 days

14 days
My final advice: Your goal should be to demonstrate that you understand every business rule and can prove it through tests. A smaller, properly tested application with clean architecture is much stronger than a visually impressive application with incomplete booking logic.

Let's build this in the correct order so that your project is ready for the Incubyte technical review.

dont give me that much long expalantion keep in mind i have to follow the business rules and apis making and testing strictly
Understood. From now on, I'll keep explanations short and practical.

For this Incubyte assessment, our priorities are:

Business Rules: Implement every rule exactly as specified.

API Development: Follow the assessment's exact endpoints, HTTP methods, request bodies and responses.

TDD: Strict Red → Green → Refactor. Write tests before implementation.

Backend Testing: JUnit 5, Mockito, MockMvc and MySQL integration tests (if Java is approved).

Database: Persistent MySQL with proper relationships and transactions.

Code Quality: Clean architecture, validation, exception handling and authorization.

Git: Meaningful commits showing TDD progress.

Our development order:

Database → Tests → Auth APIs → Event APIs → Booking APIs → Cancellation APIs → Integration Tests → React UI

One rule: We won't move to the next feature until the current feature's tests pass.

I'll guide you step by step, focusing on implementation and testing, without unnecessary explanations.

i created frontned and backend both folders and now i will implement backend first using springboot and database mysql
Perfect. We'll implement the backend first, following the assessment's business rules and strict TDD.

One important reminder: Spring Boot is not among the assessment's listed backend options, so get Incubyte's approval for it.

Step 1: Create Spring Boot project
Use Spring Initializr: Spring Initializr

Recommended configuration:

Setting

Value

Project

Maven

Language

Java

Packaging

Jar

Java

17 or 21

Framework

Spring Boot

Dependencies:

Spring Web

Spring Data JPA

MySQL Driver

Spring Security

Validation

Lombok (optional)

Spring Boot Starter Test

JWT dependencies can be added when implementing authentication.

Step 2: Backend package structure
backend/
 └── src/
     ├── main/
     │   ├── java/com/eventbooking/
     │   │   ├── auth/
     │   │   ├── user/
     │   │   ├── event/
     │   │   ├── booking/
     │   │   ├── security/
     │   │   ├── exception/
     │   │   └── config/
     │   └── resources/
     │       └── application.properties/
     │
     └── test/
         └── java/com/eventbooking/
Step 3: Our implementation sequence
Development sequence
MySQL configuration and database setup

User entity and registration tests

Authentication APIs and JWT

Event management APIs and tests

Event search APIs and tests

Ticket booking APIs and tests

Booking cancellation APIs and tests

Add seats API and tests

Full integration testing

Strict rule for every feature
Test first → Run and see failure → Implement → Run and pass → Refactor.

Don't skip this process.

Your next task: Create the Spring Boot project and share your pom.xml and folder structure here. We'll configure MySQL first, then start our first TDD test.

all the connections are done now we will create and test Tdd approch first we go step by step for this backend phase now we will go for user entity and registration test
Great. Now we'll follow strict TDD. Our first feature is User Entity + User Registration.

We will not write implementation code until the tests are written.

Step 1. Define User entity requirements
Based on the assessment, we'll use these fields:

Field

Type

Rule

id

Long

Primary key

name

String

Required

email

String

Required, unique

password

String

Store hashed password

role

Enum

USER / ADMIN

createdAt

LocalDateTime

Registration timestamp

New registrations must always receive the USER role. Users must not be able to register themselves as Admin.

Step 2. Registration test cases
We'll write these tests first:

Test case

Expected result

Register with valid details

Success

Register with existing email

Rejected

Register with invalid email

Rejected

Register with empty name

Rejected

Register with empty password

Rejected

Password storage

Must be encoded

Default role

USER

Step 3. Create test package
Inside:

src/test/java/com/eventbooking/
    auth/
        AuthServiceTest.java
We'll use:

JUnit 5

Mockito

AssertJ

Step 4. First RED test
Create AuthServiceTest.java:


package com.eventbooking.auth;

import com.eventbooking.user.User;
import com.eventbooking.user.UserRepository;
import com.eventbooking.user.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldRegisterUserWithValidDetails() {

        when(userRepository.existsByEmail("test@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User user = authService.register(
                "Test User",
                "test@gmail.com",
                "password123"
        );

        assertNotNull(user);
        assertEquals("Test User", user.getName());
        assertEquals("test@gmail.com", user.getEmail());
        assertEquals("encodedPassword", user.getPassword());
        assertEquals(Role.USER, user.getRole());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldRejectDuplicateEmail() {

        when(userRepository.existsByEmail("test@gmail.com"))
                .thenReturn(true);

        assertThrows(
                RuntimeException.class,
                () -> authService.register(
                        "Test User",
                        "test@gmail.com",
                        "password123"
                )
        );

        verify(userRepository, never()).save(any(User.class));
    }
}

This is our initial test specification. We'll replace RuntimeException with a specific custom exception when implementing the service.

Step 5. Run the tests
mvn test

Expected RED
The tests should fail initially because the implementation doesn't exist yet.

Stop here for now.

Run the tests and share:

Your package structure.

Your test execution result or error screenshot.

Then we'll implement the User entity, Role enum and UserRepository before moving to the registration service.

One feature at a time. No skipping TDD.

yes there is red
Perfect! RED phase confirmed

Now we'll move to the GREEN phase, implementing only what's needed.

Step 2: Create User Entity
Create these three files.

1. Role.java

package com.eventbooking.user;

public enum Role {
    USER,
    ADMIN
}

2. User.java

package com.eventbooking.user;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Generate getters and setters
}

3. UserRepository.java

package com.eventbooking.user;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository
        extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);
}

Current progress

RED: Registration tests written.

GREEN: User entity and repository.

GREEN: Registration service.

REFACTOR: Improve implementation.

Verify all tests pass.
Next: Create these three files. Don't write the registration service yet. Tell me when done, and we'll implement AuthService to make our tests pass.

yes now
Great. Now let's implement the AuthService — GREEN phase.

Step 1. Create AuthService.java
Package: com.eventbooking.auth


package com.eventbooking.auth;

import com.eventbooking.user.User;
import com.eventbooking.user.UserRepository;
import com.eventbooking.user.Role;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(String name, String email, String password) {

        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already registered");
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(Role.USER);

        return userRepository.save(user);
    }
}

Step 2. Add getters and setters
Ensure your User.java has getters and setters for all fields. Otherwise, the service won't compile.

Step 3. Run tests
mvn test

Expected: GREEN
Both registration tests should pass.

Step 4. Verify
Valid registration saves the user.

Duplicate email is rejected.

Password is encoded.

Default role is USER.

Invalid registration does not save a user.

One thing: We still need dedicated tests for empty name, invalid email and empty password. We'll add these before considering registration complete.

Run your tests and tell me whether both are passing.

yes
Excellent! Now before moving forward, let's complete registration testing properly.

Next: Add validation tests
We need to cover:

Empty name → rejected.

Invalid email → rejected.

Empty password → rejected.

Duplicate email → rejected without saving.

TDD rule: Write these tests first, run them and confirm RED.

Then we'll implement:

Bean Validation (@NotBlank, @Email)

Custom EmailAlreadyExistsException

Global exception handling.

After all registration tests pass, we'll move to the Registration REST API (POST /api/auth/register).

Let's finish registration completely before starting login.

yes
Let's proceed with the validation tests.

Add these methods to AuthServiceTest.java:


@Test
void shouldRejectEmptyName() {
    assertThrows(
        RuntimeException.class,
        () -> authService.register("", "test@gmail.com", "password123")
    );
}

@Test
void shouldRejectInvalidEmail() {
    assertThrows(
        RuntimeException.class,
        () -> authService.register("Test User", "invalid-email", "password123")
    );
}

@Test
void shouldRejectEmptyPassword() {
    assertThrows(
        RuntimeException.class,
        () -> authService.register("Test User", "test@gmail.com", "")
    );
}

Important: These tests must fail initially. Our current service doesn't validate these inputs.

Run:

mvn test

Expected: RED
Once confirmed, we'll implement validation properly using:

@NotBlank

@Email

@Valid

Custom validation exceptions

Don't change the service implementation yet. Tell me whether these three tests are RED.

yes its red
Perfect! RED confirmed

Now implement validation to make these tests GREEN.

Step 1. Create RegistrationRequest.java
Package: com.eventbooking.auth.dto

package com.eventbooking.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegistrationRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    // Getters and setters
}

Step 2. Update AuthService
Keep validation in the service too, so direct service calls are protected.

public User register(String name, String email, String password) {

    if (name == null || name.isBlank()) {
        throw new IllegalArgumentException("Name is required");
    }

    if (email == null ||
        !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
        throw new IllegalArgumentException("Invalid email");
    }

    if (password == null || password.isBlank()) {
        throw new IllegalArgumentException("Password is required");
    }

    if (password.length() < 8) {
        throw new IllegalArgumentException("Password must be at least 8 characters");
    }

    if (userRepository.existsByEmail(email)) {
        throw new IllegalArgumentException("Email already registered");
    }

    User user = new User();
    user.setName(name.trim());
    user.setEmail(email.trim().toLowerCase());
    user.setPassword(passwordEncoder.encode(password));
    user.setRole(Role.USER);

    return userRepository.save(user);
}

Step 3. Run tests
mvn test

Expected GREEN
Step 4. Refactor checklist

All registration tests pass.

Password is hashed.

Email uniqueness is enforced in MySQL.

Role is always USER.

Invalid input never reaches database save.
Next: We'll create the Registration REST API (POST /api/auth/register) and write MockMvc tests before implementing the controller.

yes green what the changes we have to  make for refactoring
Good! Now we enter the REFACTOR phase. Our goal is to improve code quality without changing behaviour.

Make these 5 improvements:

1. Replace RuntimeException with custom exceptions
Create EmailAlreadyExistsException.java:

public class EmailAlreadyExistsException
        extends RuntimeException {

    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}

Create InvalidRegistrationException.java:

public class InvalidRegistrationException
        extends RuntimeException {

    public InvalidRegistrationException(String message) {
        super(message);
    }
}

2. Improve AuthService
Replace IllegalArgumentException with InvalidRegistrationException.

Replace duplicate email exception with EmailAlreadyExistsException.

Extract validation into a private method.

Keep registration logic focused.

3. Use a DTO instead of returning User directly
Your service can return User internally, but your API should return a response DTO.

Never expose the password hash in API responses.

4. Improve email handling
Normalize email before checking duplicates:

email = email.trim().toLowerCase();

5. Run all tests again
mvn clean test

Refactor completion criteria

All tests pass.

No duplicate validation logic.

Custom exceptions implemented.

Password always encoded.

Default role always USER.

No password exposed in responses.
Important: Refactoring must not change expected behaviour. If a test fails, fix the implementation before proceeding.

Next feature
After refactoring, we'll implement:

POST /api/auth/register

Using MockMvc integration tests — again following RED → GREEN → REFACTOR.

okat
Great. Finish the refactoring and run mvn clean test.

Once everything passes, we'll move to the Registration REST API with MockMvc tests, following strict TDD.

yes all okay lets go for next step
Let's start the next feature: User Registration REST API.

Endpoint required by the assessment:

POST /api/auth/register

We'll follow strict TDD again.

Step 1. Define API behaviour
Scenario

Expected HTTP status

Successful registration

201 Created

Duplicate email

409 Conflict

Invalid email

400 Bad Request

Empty name

400 Bad Request

Empty password

400 Bad Request

Password shorter than 8 characters

400 Bad Request

Step 2. Write MockMvc tests first (RED)
Create:

src/test/java/com/eventbooking/auth/AuthControllerTest.java


package com.eventbooking.auth;

import com.eventbooking.user.User;
import com.eventbooking.user.Role;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Test
    void shouldRegisterUserSuccessfully() throws Exception {

        User user = new User();
        user.setId(1L);
        user.setName("Test User");
        user.setEmail("test@gmail.com");
        user.setRole(Role.USER);
        user.setPassword("encodedPassword");

        when(authService.register(
                "Test User",
                "test@gmail.com",
                "password123"
        )).thenReturn(user);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Test User",
                      "email": "test@gmail.com",
                      "password": "password123"
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test User"))
                .andExpect(jsonPath("$.email").value("test@gmail.com"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void shouldRejectInvalidRegistrationRequest() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "",
                      "email": "invalid-email",
                      "password": ""
                    }
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }
}

Step 3. Run tests
mvn test

Expected: RED
The controller doesn't exist yet, so compilation or test execution should fail.

Step 4. Our next implementation
After confirming RED, we'll create:

auth/
 ├── AuthController.java
 └── dto/
      ├── RegistrationRequest.java
      └── RegistrationResponse.java
We'll also handle duplicate-email exceptions through your global exception handler.

Stop here. Run the tests and tell me whether you get RED. We'll implement the controller only after that.

first we check the autharization test then we go for registration
Yes. Before registration API, let's verify Authorization and Authentication tests separately.

One distinction:

Authentication: Who is logged in? (JWT)

Authorization: What is the logged-in user's permission? (USER / ADMIN)

Step 1. Authorization test cases
We'll verify these requirements:

Test case

Expected

Unauthenticated user accesses protected API

401

USER accesses Admin API

403

ADMIN accesses Admin API

Allowed

USER accesses permitted API

Allowed

Step 2. Write authorization tests first (RED)
Create SecurityAuthorizationTest.java.


package com.eventbooking.security;

import com.eventbooking.user.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthorizationTestController.class)
class SecurityAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void unauthenticatedUserShouldReceive401() throws Exception {
        mockMvc.perform(get("/api/admin/test"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void normalUserShouldReceive403ForAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/admin/test")
                .with(user("test").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminShouldAccessAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/admin/test")
                .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }
}

Add spring-security-test as a test dependency if it isn't already present.

Step 3. Expected result
RED
These tests should initially fail because the test controller and security configuration aren't implemented yet.

Important: These are authorization tests using mocked security identities, not JWT integration tests. We'll test actual JWT authentication separately.

Run the tests and share the result. Then we'll implement security configuration to make them GREEN.

yes
Great. Before implementation, confirm one thing: did all three authorization tests show RED?

If yes, we'll proceed with:

Create AuthorizationTestController.

Configure Spring Security.

Implement USER and ADMIN role restrictions.

Run all three tests again (GREEN).

Refactor and verify.

Don't move to registration API yet. First we'll complete authorization testing.

yes
Event Management — Test 1: Create Event
Business requirement: Only ADMIN can create an event. Every event must have a unique event code and valid event details.
Step 1 — Create the test class
Create:

src/test/java/com/eventbooking/event/EventServiceTest.java
Step 2 — Write the first failing test (RED)
For now, test only successful event creation. We'll test duplicate event codes and validation separately.
package com.eventbooking.event;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    @Test
    void shouldCreateEventSuccessfully() {

        Event event = new Event();
        event.setEventCode("EVT101");
        event.setName("Java Conference");
        event.setVenue("Bangalore");
        event.setCategory("CONFERENCE");
        event.setDateTime(LocalDateTime.now().plusDays(10));
        event.setTicketPrice(new BigDecimal("500"));
        event.setSeatsAvailable(100);

        when(eventRepository.existsByEventCode("EVT101"))
                .thenReturn(false);

        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event savedEvent = eventService.createEvent(event);

        assertNotNull(savedEvent);
        assertEquals("EVT101", savedEvent.getEventCode());
        assertEquals("Java Conference", savedEvent.getName());
        assertEquals(100, savedEvent.getSeatsAvailable());

        verify(eventRepository).save(any(Event.class));
    }
}


Step 3 — Run the test
Okay! I'll give you the complete first Event Creation module together, including entity, repository, service, tests and implementation.

We'll still maintain TDD: write tests first, run RED, implement the code, run GREEN, then refactor.
1. Event module structure
Create this package structure:
com.eventbooking
└── event
    ├── Event.java
    ├── EventRepository.java
    ├── EventService.java
    ├── EventController.java
    ├── dto
    │   └── EventRequest.java
    └── exception
        └── DuplicateEventCodeException.java

src/test/java/com/eventbooking/event
    └── EventServiceTest.java


2. RED — Write test cases first
Create EventServiceTest.java:

package com.eventbooking.event;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    private Event createValidEvent() {
        Event event = new Event();
        event.setEventCode("EVT101");
        event.setName("Java Conference");
        event.setVenue("Bangalore");
        event.setCategory("CONFERENCE");
        event.setDateTime(LocalDateTime.now().plusDays(10));
        event.setTicketPrice(new BigDecimal("500"));
        event.setSeatsAvailable(100);
        return event;
    }

    @Test
    void shouldCreateEventSuccessfully() {
        Event event = createValidEvent();

        when(eventRepository.existsByEventCode("EVT101"))
                .thenReturn(false);

        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event savedEvent = eventService.createEvent(event);

        assertNotNull(savedEvent);
        assertEquals("EVT101", savedEvent.getEventCode());
        assertEquals("Java Conference", savedEvent.getName());
        assertEquals(100, savedEvent.getSeatsAvailable());

        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void shouldRejectDuplicateEventCode() {
        Event event = createValidEvent();

        when(eventRepository.existsByEventCode("EVT101"))
                .thenReturn(true);

        assertThrows(
                DuplicateEventCodeException.class,
                () -> eventService.createEvent(event)
        );

        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void shouldRejectPastEvent() {
        Event event = createValidEvent();
        event.setDateTime(LocalDateTime.now().minusDays(1));

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.createEvent(event)
        );

        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void shouldRejectZeroTicketPrice() {
        Event event = createValidEvent();
        event.setTicketPrice(BigDecimal.ZERO);

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.createEvent(event)
        );

        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void shouldRejectNegativeSeats() {
        Event event = createValidEvent();
        event.setSeatsAvailable(-5);

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.createEvent(event)
        );

        verify(eventRepository, never()).save(any(Event.class));
    }
}



These tests cover:
1. Successful event creation.
2. Duplicate event code.
3. Past event rejection.
4. Invalid ticket price.
5. Negative seats.
3. GREEN — Implement the code
A. Event.java

package com.eventbooking.event;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "events",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_event_code",
            columnNames = "event_code"
        )
    }
)
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_code", nullable = false, unique = true)
    private String eventCode;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String venue;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private LocalDateTime dateTime;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal ticketPrice;

    @Column(nullable = false)
    private Integer seatsAvailable;

    public Long getId() {
        return id;
    }

    public String getEventCode() {
        return eventCode;
    }

    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public BigDecimal getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(BigDecimal ticketPrice) {
        this.ticketPrice = ticketPrice;
    }

    public Integer getSeatsAvailable() {
        return seatsAvailable;
    }

    public void setSeatsAvailable(Integer seatsAvailable) {
        this.seatsAvailable = seatsAvailable;
    }
}



B. EventRepository.java

package com.eventbooking.event;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {

    boolean existsByEventCode(String eventCode);
}



C. DuplicateEventCodeException.java

package com.eventbooking.event.exception;

public class DuplicateEventCodeException extends RuntimeException {

    public DuplicateEventCodeException(String message) {
        super(message);
    }
}



D. EventService.java

package com.eventbooking.event;

import com.eventbooking.event.exception.DuplicateEventCodeException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public Event createEvent(Event event) {

        if (eventRepository.existsByEventCode(event.getEventCode())) {
            throw new DuplicateEventCodeException(
                    "Event code already exists"
            );
        }

        if (event.getDateTime() == null ||
                !event.getDateTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Event date must be in the future"
            );
        }

        if (event.getTicketPrice() == null ||
                event.getTicketPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Ticket price must be greater than zero"
            );
        }

        if (event.getSeatsAvailable() == null ||
                event.getSeatsAvailable() < 0) {
            throw new IllegalArgumentException(
                    "Seats cannot be negative"
            );
        }

        return eventRepository.save(event);
    }
}



4. GREEN — Run tests
Run:
mvn test -Dtest=EventServiceTest


Expected GREEN
All five tests should pass.
5. REFACTOR — Things to improve
After GREEN:
- Use Clock injection instead of directly calling LocalDateTime.now() to make time-based tests deterministic.
- Normalize eventCode (trim and uppercase).
- Use Bean Validation for request fields.
- Handle database uniqueness violations to protect against concurrent duplicate requests.
- Use DTOs rather than accepting JPA entities directly from HTTP requests.
6. Event API controller
Once the service tests pass, create the REST endpoint.

EventController.java:

package com.eventbooking.event;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    public ResponseEntity<Event> createEvent(@RequestBody Event event) {
        Event savedEvent = eventService.createEvent(event);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedEvent);
    }
}


2. Event entity
Event.java

package com.eventbooking.event;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "events",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_event_code",
        columnNames = "event_code"
    )
)
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_code", nullable = false, unique = true)
    private String eventCode;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String venue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventCategory category;

    @Column(nullable = false)
    private LocalDateTime dateTime;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal ticketPrice;

    @Column(nullable = false)
    private Integer seatsAvailable;

    public Long getId() { return id; }

    public String getEventCode() { return eventCode; }
    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public EventCategory getCategory() { return category; }
    public void setCategory(EventCategory category) {
        this.category = category;
    }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public BigDecimal getTicketPrice() { return ticketPrice; }
    public void setTicketPrice(BigDecimal ticketPrice) {
        this.ticketPrice = ticketPrice;
    }

    public Integer getSeatsAvailable() { return seatsAvailable; }
    public void setSeatsAvailable(Integer seatsAvailable) {
        this.seatsAvailable = seatsAvailable;
    }
}

EventCategory.java

package com.eventbooking.event;

public enum EventCategory {
    CONCERT,
    CONFERENCE,
    SPORTS,
    THEATRE
}

3. DTO classes
EventRequest.java

package com.eventbooking.event.dto;

import com.eventbooking.event.EventCategory;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventRequest(

    @NotBlank
    String eventCode,

    @NotBlank
    String name,

    @NotBlank
    String venue,

    @NotNull
    EventCategory category,

    @NotNull
    LocalDateTime dateTime,

    @NotNull
    @DecimalMin(value = "0.00", inclusive = false)
    BigDecimal ticketPrice,

    @NotNull
    @Min(0)
    Integer seatsAvailable

) {}

EventResponse.java

package com.eventbooking.event.dto;

import com.eventbooking.event.EventCategory;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventResponse(
    Long id,
    String eventCode,
    String name,
    String venue,
    EventCategory category,
    LocalDateTime dateTime,
    BigDecimal ticketPrice,
    Integer seatsAvailable
) {}

AddSeatsRequest.java

package com.eventbooking.event.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AddSeatsRequest(
    @NotNull
    @Min(1)
    Integer seats
) {}

4. Repository
EventRepository.java

package com.eventbooking.event;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    boolean existsByEventCode(String eventCode);

    boolean existsByEventCodeAndIdNot(String eventCode, Long id);

    List<Event> findByDateTimeAfterOrderByDateTimeAsc(
        LocalDateTime now
    );

    @Modifying
    @Query("""
        UPDATE Event e
        SET e.seatsAvailable = e.seatsAvailable + :seats
        WHERE e.id = :eventId
        """)
    int addSeats(
        @Param("eventId") Long eventId,
        @Param("seats") int seats
    );

    @Query("""
        SELECT e FROM Event e
        WHERE e.dateTime > :now
        AND (:name IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%')))
        AND (:venue IS NULL OR LOWER(e.venue) LIKE LOWER(CONCAT('%', :venue, '%')))
        AND (:category IS NULL OR e.category = :category)
        AND (:startDate IS NULL OR e.dateTime >= :startDate)
        AND (:endDate IS NULL OR e.dateTime <= :endDate)
        AND (:minPrice IS NULL OR e.ticketPrice >= :minPrice)
        AND (:maxPrice IS NULL OR e.ticketPrice <= :maxPrice)
        ORDER BY e.dateTime ASC
        """)
    List<Event> searchUpcomingEvents(
        @Param("now") LocalDateTime now,
        @Param("name") String name,
        @Param("venue") String venue,
        @Param("category") EventCategory category,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice
    );
}

5. Exceptions
DuplicateEventCodeException.java

package com.eventbooking.event.exception;

public class DuplicateEventCodeException extends RuntimeException {
    public DuplicateEventCodeException(String message) {
        super(message);
    }
}

EventNotFoundException.java

package com.eventbooking.event.exception;

public class EventNotFoundException extends RuntimeException {
    public EventNotFoundException(String message) {
        super(message);
    }
}

6. Event mapper
EventMapper.java

package com.eventbooking.event;

import com.eventbooking.event.dto.EventRequest;
import com.eventbooking.event.dto.EventResponse;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public Event toEntity(EventRequest request) {
        Event event = new Event();
        event.setEventCode(request.eventCode().trim().toUpperCase());
        event.setName(request.name().trim());
        event.setVenue(request.venue().trim());
        event.setCategory(request.category());
        event.setDateTime(request.dateTime());
        event.setTicketPrice(request.ticketPrice());
        event.setSeatsAvailable(request.seatsAvailable());
        return event;
    }

    public void updateEntity(Event event, EventRequest request) {
        event.setEventCode(request.eventCode().trim().toUpperCase());
        event.setName(request.name().trim());
        event.setVenue(request.venue().trim());
        event.setCategory(request.category());
        event.setDateTime(request.dateTime());
        event.setTicketPrice(request.ticketPrice());
        event.setSeatsAvailable(request.seatsAvailable());
    }

    public EventResponse toResponse(Event event) {
        return new EventResponse(
            event.getId(),
            event.getEventCode(),
            event.getName(),
            event.getVenue(),
            event.getCategory(),
            event.getDateTime(),
            event.getTicketPrice(),
            event.getSeatsAvailable()
        );
    }
}

7. Event service
EventService.java

package com.eventbooking.event;

import com.eventbooking.event.dto.EventRequest;
import com.eventbooking.event.dto.EventResponse;
import com.eventbooking.event.exception.DuplicateEventCodeException;
import com.eventbooking.event.exception.EventNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

@Service
public class EventService {

    private final EventRepository repository;
    private final EventMapper mapper;

    public EventService(EventRepository repository, EventMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public EventResponse createEvent(EventRequest request) {

        String code = normalizeCode(request.eventCode());

        if (repository.existsByEventCode(code)) {
            throw new DuplicateEventCodeException(
                "Event code already exists"
            );
        }

        Event event = mapper.toEntity(request);
        event.setEventCode(code);

        return mapper.toResponse(repository.save(event));
    }

    @Transactional
    public EventResponse updateEvent(Long id, EventRequest request) {

        Event event = repository.findById(id)
            .orElseThrow(() ->
                new EventNotFoundException("Event not found")
            );

        String code = normalizeCode(request.eventCode());

        if (repository.existsByEventCodeAndIdNot(code, id)) {
            throw new DuplicateEventCodeException(
                "Event code already exists"
            );
        }

        mapper.updateEntity(event, request);
        event.setEventCode(code);

        return mapper.toResponse(repository.save(event));
    }

    @Transactional
    public void deleteEvent(Long id) {

        Event event = repository.findById(id)
            .orElseThrow(() ->
                new EventNotFoundException("Event not found")
            );

        repository.delete(event);
    }

    @Transactional
    public void addSeats(Long id, int seats) {

        if (seats < 1) {
            throw new IllegalArgumentException(
                "Seats must be at least 1"
            );
        }

        int updated = repository.addSeats(id, seats);

        if (updated == 0) {
            throw new EventNotFoundException("Event not found");
        }
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getUpcomingEvents() {

        return repository
            .findByDateTimeAfterOrderByDateTimeAsc(LocalDateTime.now())
            .stream()
            .map(mapper::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<EventResponse> searchEvents(
        String name,
        String venue,
        EventCategory category,
        LocalDateTime startDate,
        LocalDateTime endDate,
        BigDecimal minPrice,
        BigDecimal maxPrice
    ) {
        if (minPrice != null && minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Minimum price cannot be negative");
        }

        if (maxPrice != null && maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Maximum price cannot be negative");
        }

        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException(
                "Minimum price cannot exceed maximum price"
            );
        }

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                "Start date cannot be after end date"
            );
        }

        return repository.searchUpcomingEvents(
            LocalDateTime.now(),
            blankToNull(name),
            blankToNull(venue),
            category,
            startDate,
            endDate,
            minPrice,
            maxPrice
        ).stream().map(mapper::toResponse).toList();
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}

Important implementation note: The addSeats query is a database-side increment, so concurrent additions do not overwrite each other. When we implement booking, we must also make seat deduction atomic and prevent it from racing with booking requests.
8. Event controller
EventController.java

package com.eventbooking.event;

import com.eventbooking.event.dto.*;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<EventResponse> createEvent(
        @Valid @RequestBody EventRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.createEvent(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventResponse> updateEvent(
        @PathVariable Long id,
        @Valid @RequestBody EventRequest request
    ) {
        return ResponseEntity.ok(service.updateEvent(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        service.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/add-seats")
    public ResponseEntity<Void> addSeats(
        @PathVariable Long id,
        @Valid @RequestBody AddSeatsRequest request
    ) {
        service.addSeats(id, request.seats());
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<EventResponse>> getUpcomingEvents() {
        return ResponseEntity.ok(service.getUpcomingEvents());
    }

    @GetMapping("/search")
    public ResponseEntity<List<EventResponse>> searchEvents(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) String venue,
        @RequestParam(required = false) EventCategory category,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime startDate,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime endDate,
        @RequestParam(required = false) BigDecimal minPrice,
        @RequestParam(required = false) BigDecimal maxPrice
    ) {
        return ResponseEntity.ok(
            service.searchEvents(
                name, venue, category,
                startDate, endDate, minPrice, maxPrice
            )
        );
    }
}

9. Spring Security authorization
In your existing SecurityConfig, make sure these rules are included in the existing filter chain. Don't create a second filter chain just for events.
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/auth/**").permitAll()
    .requestMatchers(
        org.springframework.http.HttpMethod.POST,
        "/api/events"
    ).hasRole("ADMIN")
    .requestMatchers(
        org.springframework.http.HttpMethod.PUT,
        "/api/events/**"
    ).hasRole("ADMIN")
    .requestMatchers(
        org.springframework.http.HttpMethod.DELETE,
        "/api/events/**"
    ).hasRole("ADMIN")
    .requestMatchers(
        org.springframework.http.HttpMethod.POST,
        "/api/events/*/add-seats"
    ).hasRole("ADMIN")
    .requestMatchers("/api/events/**").authenticated()
    .anyRequest().authenticated()
)
Your JWT filter must populate the authenticated user's role as ROLE_ADMIN or ROLE_USER for hasRole() to work.
10. Event API examples
Create event

POST /api/events
{
  "eventCode": "EVT101",
  "name": "Java Conference",
  "venue": "Bangalore",
  "category": "CONFERENCE",
  "dateTime": "2027-02-15T10:00:00",
  "ticketPrice": 500,
  "seatsAvailable": 100
}
Update event

PUT /api/events/1

Use the same request structure.

Delete event

DELETE /api/events/1

Add seats

POST /api/events/1/add-seats
{
  "seats": 50
}
Upcoming events

GET /api/events

Search events

GET /api/events/search?name=Java&venue=Bangalore&category=CONFERENCE&minPrice=100&maxPrice=1000
11. Event test cases
Before considering the module complete, write and run these tests.
No.	Test case	Expected
1	Create event successfully	201
2	Duplicate event code	409
3	Missing event name	400
4	Missing event code	400
5	Negative ticket price	400
6	Negative seats	400
7	Update existing event	200
8	Update with duplicate code	409
9	Update nonexistent event	404
10	Delete existing event	204
11	Delete nonexistent event	404
12	Add positive seats	200
13	Add zero seats	400
14	Add seats to nonexistent event	404
15	Get upcoming events	200
16	Exclude past events	Not returned
17	Search by name	Matching events
18	Search by venue	Matching events
19	Search by category	Matching events
20	Filter by date range	Matching events
21	Filter by price range	Matching events
22	USER creates event	403
23	ADMIN creates event	201
24	Unauthenticated user accesses events	401
EventServiceTest.java
Create this file:

backend/src/test/java/com/eventbooking/event/EventServiceTest.java

package com.eventbooking.event;

import com.eventbooking.event.dto.AddSeatsRequest;
import com.eventbooking.event.dto.EventRequest;
import com.eventbooking.event.dto.EventResponse;
import com.eventbooking.event.exception.DuplicateEventCodeException;
import com.eventbooking.event.exception.EventNotFoundException;
import com.eventbooking.event.repository.EventRepository;
import com.eventbooking.event.service.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    private Event event;
    private EventRequest eventRequest;

    @BeforeEach
    void setUp() {
        event = new Event();
        event.setId(1L);
        event.setEventCode("EVT101");
        event.setName("Java Conference");
        event.setVenue("Bangalore");
        event.setCategory(EventCategory.CONFERENCE);
        event.setDateTime(LocalDateTime.now().plusDays(10));
        event.setTicketPrice(new BigDecimal("500.00"));
        event.setSeatsAvailable(100);

        eventRequest = new EventRequest(
                "EVT101",
                "Java Conference",
                "Bangalore",
                EventCategory.CONFERENCE,
                LocalDateTime.now().plusDays(10),
                new BigDecimal("500.00"),
                100
        );
    }

    // CREATE EVENT

    @Test
    void shouldCreateEventSuccessfully() {

        when(eventRepository.existsByEventCode("EVT101"))
                .thenReturn(false);

        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> {
                    Event saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        EventResponse response = eventService.createEvent(eventRequest);

        assertNotNull(response);
        assertEquals("EVT101", response.eventCode());
        assertEquals("Java Conference", response.name());

        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void shouldRejectDuplicateEventCode() {

        when(eventRepository.existsByEventCode("EVT101"))
                .thenReturn(true);

        assertThrows(
                DuplicateEventCodeException.class,
                () -> eventService.createEvent(eventRequest)
        );

        verify(eventRepository, never()).save(any(Event.class));
    }

    // UPDATE EVENT

    @Test
    void shouldUpdateEventSuccessfully() {

        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));

        when(eventRepository.existsByEventCodeAndIdNot("EVT101", 1L))
                .thenReturn(false);

        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EventResponse response = eventService.updateEvent(1L, eventRequest);

        assertNotNull(response);
        assertEquals("Java Conference", response.name());

        verify(eventRepository).save(event);
    }

    @Test
    void shouldRejectDuplicateCodeDuringUpdate() {

        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));

        EventRequest duplicateRequest = new EventRequest(
                "EVT202",
                "New Conference",
                "Mumbai",
                EventCategory.CONFERENCE,
                LocalDateTime.now().plusDays(15),
                new BigDecimal("600.00"),
                100
        );

        when(eventRepository.existsByEventCodeAndIdNot("EVT202", 1L))
                .thenReturn(true);

        assertThrows(
                DuplicateEventCodeException.class,
                () -> eventService.updateEvent(1L, duplicateRequest)
        );

        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingEvent() {

        when(eventRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                EventNotFoundException.class,
                () -> eventService.updateEvent(99L, eventRequest)
        );
    }

    // DELETE EVENT

    @Test
    void shouldDeleteEventSuccessfully() {

        when(eventRepository.existsById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> eventService.deleteEvent(1L));

        verify(eventRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingEvent() {

        when(eventRepository.existsById(99L)).thenReturn(false);

        assertThrows(
                EventNotFoundException.class,
                () -> eventService.deleteEvent(99L)
        );

        verify(eventRepository, never()).deleteById(99L);
    }

    // ADD SEATS

    @Test
    void shouldAddSeatsSuccessfully() {

        when(eventRepository.addSeats(1L, 50)).thenReturn(1);
        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));

        EventResponse response = eventService.addSeats(
                1L,
                new AddSeatsRequest(50)
        );

        assertNotNull(response);
        verify(eventRepository).addSeats(1L, 50);
    }

    @Test
    void shouldThrowExceptionWhenAddingSeatsToNonExistingEvent() {

        when(eventRepository.addSeats(99L, 50)).thenReturn(0);

        assertThrows(
                EventNotFoundException.class,
                () -> eventService.addSeats(99L, new AddSeatsRequest(50))
        );
    }

    // UPCOMING EVENTS

    @Test
    void shouldReturnUpcomingEvents() {

        when(eventRepository.findUpcomingEvents(any(LocalDateTime.class)))
                .thenReturn(List.of(event));

        List<EventResponse> responses = eventService.getUpcomingEvents();

        assertEquals(1, responses.size());
        assertEquals("EVT101", responses.get(0).eventCode());
    }

    @Test
    void shouldReturnEmptyListWhenNoUpcomingEventsExist() {

        when(eventRepository.findUpcomingEvents(any(LocalDateTime.class)))
                .thenReturn(List.of());

        List<EventResponse> responses = eventService.getUpcomingEvents();

        assertTrue(responses.isEmpty());
    }

    // SEARCH EVENTS

    @Test
    void shouldSearchEventsSuccessfully() {

        when(eventRepository.searchEvents(
                any(LocalDateTime.class),
                eq("Java"),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                isNull()
        )).thenReturn(List.of(event));

        List<EventResponse> responses = eventService.searchEvents(
                "Java",
                null,
                null,
                null,
                null,
                null
        );

        assertEquals(1, responses.size());
        assertEquals("Java Conference", responses.get(0).name());
    }

    @Test
    void shouldReturnEmptyListWhenNoMatchingEventsFound() {

        when(eventRepository.searchEvents(
                any(LocalDateTime.class),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                isNull()
        )).thenReturn(List.of());

        List<EventResponse> responses = eventService.searchEvents(
                null, null, null, null, null, null
        );

        assertTrue(responses.isEmpty());
    }
}



2. Important: check your project signatures
This test assumes the following signatures from the event module implementation:
- EventRequest is a Java record with seven parameters.
- AddSeatsRequest is a record with one integer parameter.
- EventResponse is a record with eventCode() and name() accessors.
- EventService has createEvent, updateEvent, deleteEvent, addSeats, getUpcomingEvents, and searchEvents.
- EventRepository has the methods used in the mocks.
If your constructor or method signatures differ, adjust the tests to match your actual code rather than changing working production code just to satisfy the test.
3. Run the tests
From the backend directory:
mvn test


Not yet verified
 These are test cases to run, not confirmed passing tests. Some may need adjustment to match your actual service and repository signatures.
4. TDD checklist
- [ ] Run tests and identify compilation failures or RED tests.
- [ ] Fix only the test setup/signature mismatches first.
- [ ] Make each failing behavior pass in the service.
- [ ] Refactor only after GREEN.
- [ ] Run the full backend test suite again.
- [ ] Commit the completed event-service tests and implementations
