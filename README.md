# Cinema Backend

Spring Boot 3 backend for a cinema seat-booking platform with JWT auth, Google OAuth2 login, MySQL, Redis, Stripe payments, QR tickets, Flyway migrations, and Swagger.

## Stack

- Java 17
- Spring Boot 3.x
- Spring Security 6
- MySQL 8
- Redis
- Stripe Java SDK
- Spring Data JPA + Hibernate
- Lombok + MapStruct
- ZXing
- Springdoc OpenAPI

## Setup

1. Create a MySQL database named `cinema_db` or let the default JDBC URL create it.
2. Start Redis locally or point the app at an existing Redis instance.
3. Configure the required environment variables.
4. Run:

```bash
mvn spring-boot:run
```

5. Open Swagger UI at `http://localhost:8080/swagger-ui.html`.

## Environment Variables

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

## Notes

- Access token expiry is 15 minutes.
- Refresh token expiry is 7 days and is issued as an HttpOnly cookie.
- Logout blacklists the access token in Redis until the JWT expires.
- Screen creation auto-generates seats in 10-seat rows, with the first two rows marked as VIP.
- Online bookings create Stripe PaymentIntents; walk-in bookings create cash payments immediately.
- Resale purchase charges the buyer in full and refunds 50% of the original online payment when a Stripe payment intent exists.
- QR tickets are written under the configured uploads directory and validated by signed payload.

## Packages

```text
src/main/java/com/cinema
├── admin
├── auth
├── booking
├── cinema
├── common
├── config
├── movie
├── payment
├── resale
├── review
├── showing
├── staff
└── user
```
