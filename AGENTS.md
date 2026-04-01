# AGENTS.md

## Project Overview

This repository is a Spring Boot 3 backend for a cinema platform. It supports:

- user registration/login with JWT
- Google OAuth2 login
- cinema, screen, movie, and showing management
- seat availability and booking
- Stripe-based online payments
- staff walk-in bookings and ticket validation
- ticket resale between users
- movie reviews
- admin reporting

The main application package is `com.cinema`.

## Stack

- Java 17
- Spring Boot 3.3.x
- Spring Security 6
- Spring Data JPA / Hibernate
- MySQL 8
- Redis
- Flyway
- Stripe Java SDK
- MapStruct
- Lombok
- ZXing
- springdoc OpenAPI / Swagger

Build file: `pom.xml`

## Runtime Setup

Primary config file: `src/main/resources/application.yml`

Important environment variables:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `REDIS_HOST`
- `REDIS_PORT`
- `REDIS_PASSWORD`
- `JWT_SECRET_BASE64`
- `QR_SIGNING_SECRET`
- `STRIPE_SECRET_KEY`
- `STRIPE_WEBHOOK_SECRET`
- `GOOGLE_CLIENT_ID`
- `GOOGLE_CLIENT_SECRET`
- `GOOGLE_REDIRECT_URI`
- `COOKIE_SECURE`
- `UPLOAD_DIR`
- `SERVER_PORT`

Defaults assume local MySQL on `cinema_db`, local Redis, and server port `8080`.

## Package Map

- `auth`: JWT auth, Google OAuth2 login, refresh/logout flow, blacklist handling
- `booking`: booking creation, payment confirmation, QR generation, booking history
- `cinema`: cinemas and screens
- `movie`: movie catalog
- `showing`: showings and seat availability
- `payment`: Stripe integration and webhook endpoint
- `resale`: resale listing and purchase flow
- `review`: movie review flow
- `staff`: staff assignments, walk-in sales, ticket validation
- `admin`: admin CRUD endpoints and reporting
- `user`: user entity, role management, staff creation support
- `common`: shared exceptions, pagination DTO, security/utils
- `config`: security, Redis, Stripe, Swagger

## Roles And Access Model

Defined in `src/main/java/com/cinema/user/Role.java`:

- `VISITOR`
- `USER`
- `STAFF`
- `ADMIN`

Security behavior lives in `src/main/java/com/cinema/config/SecurityConfig.java`.

Public routes:

- `/api/auth/**`
- Swagger docs
- read-only cinema/movie routes
- `/api/resale` listing endpoint

Everything else requires authentication, with finer restrictions enforced by `@PreAuthorize`.

## Core Business Rules

These are the most important behaviors to preserve:

### Authentication

- Access tokens expire after 15 minutes.
- Refresh tokens expire after 7 days.
- Refresh token is also returned in an HttpOnly cookie named `refresh_token`.
- Logout blacklists the bearer token in Redis until expiry.

### Screens And Seats

- Creating a screen auto-generates seats if none exist yet.
- Seat generation is in `src/main/java/com/cinema/cinema/ScreenService.java`.
- Seats are generated in rows of 10.
- First two rows are `VIP`; remaining rows are `STANDARD`.

### Booking Flow

- Booking creation is in `src/main/java/com/cinema/booking/BookingService.java`.
- Online booking creates one `Booking` row per seat.
- New online bookings start as `PENDING`.
- A single Stripe PaymentIntent is created for the batch, but a `Payment` row is stored per booking.
- Seats are treated as unavailable when a booking for that showing is `PENDING`, `CONFIRMED`, or `RESALE`.
- Payment confirmation marks bookings `CONFIRMED`, marks payments `PAID`, and generates QR images.

### Walk-In Booking

- Staff/admin can create walk-in bookings.
- Walk-in bookings skip Stripe.
- Walk-in payments are stored as `CASH` + `PAID`.
- Walk-in bookings are immediately `CONFIRMED`.

### QR Tickets

- QR logic is in `src/main/java/com/cinema/booking/QrCodeService.java`.
- QR payload includes `bookingId`, `showingId`, `userId`, and `issuedAt`.
- Payload is signed using `QrPayloadSigner`.
- PNG files are written to `UPLOAD_DIR` and the booking stores the generated path.
- Staff validation decodes the base64 image and marks the booking as validated.

### Resale

- A user must first mark their booking as `RESALE`, then create a resale listing.
- Resale listings are stored in the `resales` table.
- Refund amount is 50% of the original seat price.
- Buyer pays full price through Stripe.
- If the original booking had a Stripe payment intent, the seller gets a 50% refund and the original payment is marked `REFUNDED`.
- Ownership of the booking is transferred to the buyer, and a fresh QR code is generated.

### Reviews

- Reviews are tied to `booking_id`.
- Schema enforces one review per booking.
- Rating is constrained to 1..5.

### Admin Reporting

- Reporting logic is in `src/main/java/com/cinema/admin/StatsService.java`.
- Sales stats are calculated in memory from repository results.
- Occupancy is also calculated in memory.
- If performance work is needed later, this service is a good optimization target.

## HTTP Surface

Main route groups:

- `/api/auth`
- `/api/cinemas`
- `/api/movies`
- `/api/showings`
- `/api/bookings`
- `/api/resale`
- `/api/reviews`
- `/api/staff`
- `/api/admin/*`
- `/api/payments/webhook`

Swagger UI: `/swagger-ui.html`

## Data Model

Flyway migration: `src/main/resources/db/migration/V1__init_schema.sql`

Main tables:

- `users`
- `cinemas`
- `screens`
- `movies`
- `showings`
- `seats`
- `bookings`
- `payments`
- `resales`
- `reviews`
- `staff_assignments`

Notable schema constraints:

- unique user email
- unique Google ID
- unique `(screen_id, seat_row, seat_number)`
- unique resale per original booking
- unique review per booking

## Important Files To Read First

When changing behavior, start with:

- `src/main/java/com/cinema/config/SecurityConfig.java`
- `src/main/java/com/cinema/auth/AuthService.java`
- `src/main/java/com/cinema/booking/BookingService.java`
- `src/main/java/com/cinema/booking/QrCodeService.java`
- `src/main/java/com/cinema/resale/ResaleService.java`
- `src/main/java/com/cinema/staff/StaffService.java`
- `src/main/java/com/cinema/showing/ShowingService.java`
- `src/main/java/com/cinema/cinema/ScreenService.java`
- `src/main/java/com/cinema/admin/StatsService.java`
- `src/main/java/com/cinema/common/exception/GlobalExceptionHandler.java`

## Known Gaps / Current Caveats

- There is no `src/test` tree yet.
- The Stripe webhook endpoint currently validates/parses the event but does not update domain state.
- The workspace contains `target/` build output and generated sources; do not edit generated files under `target/`.
- This folder currently has no `.git` directory, so git history/status may be unavailable in this workspace copy.

## Conventions For Future Agents

- Prefer editing code under `src/main/java` and `src/main/resources`.
- Treat `target/` as generated output.
- Preserve booking seat-locking behavior unless intentionally redesigning reservations.
- Be careful with status enums because availability, resale, reporting, and validation logic depend on them.
- Keep exception responses aligned with `GlobalExceptionHandler` and Spring `ProblemDetail`.
- If adding payment logic, check both `BookingService` and `ResaleService` so online and resale flows stay consistent.
- If changing auth or token handling, also review cookie behavior and Redis blacklist usage.

## Local Run Commands

Typical local commands:

```bash
mvn spring-boot:run
```

```bash
mvn test
```

```bash
mvn -q -DskipTests compile
```

## Short Mental Model

Think of the app as:

1. Admin manages catalog and operations data.
2. Users browse public cinema/movie/showing endpoints.
3. Users reserve seats, pay, and receive signed QR tickets.
4. Staff can sell walk-in tickets and validate QR tickets at entry.
5. Users can resell confirmed bookings, with a 50% refund policy for the seller.
