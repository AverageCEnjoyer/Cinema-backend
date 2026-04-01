CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(180) NOT NULL,
    password VARCHAR(255) NULL,
    role VARCHAR(20) NOT NULL,
    google_id VARCHAR(120) NULL,
    is_active BIT NOT NULL DEFAULT b'1',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT uk_users_google_id UNIQUE (google_id)
);

CREATE TABLE cinemas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    city VARCHAR(120) NOT NULL,
    address VARCHAR(255) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE screens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL,
    total_seats INT NOT NULL,
    cinema_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_screens_cinema FOREIGN KEY (cinema_id) REFERENCES cinemas (id)
);

CREATE TABLE movies (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(180) NOT NULL,
    description TEXT NULL,
    duration INT NOT NULL,
    genre VARCHAR(80) NOT NULL,
    poster_url VARCHAR(255) NULL,
    rating VARCHAR(20) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE showings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    movie_id BIGINT NOT NULL,
    screen_id BIGINT NOT NULL,
    start_time DATETIME(6) NOT NULL,
    end_time DATETIME(6) NOT NULL,
    price_per_seat DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_showings_movie FOREIGN KEY (movie_id) REFERENCES movies (id),
    CONSTRAINT fk_showings_screen FOREIGN KEY (screen_id) REFERENCES screens (id)
);

CREATE TABLE seats (
    id BIGINT NOT NULL AUTO_INCREMENT,
    screen_id BIGINT NOT NULL,
    seat_row VARCHAR(1) NOT NULL,
    seat_number INT NOT NULL,
    type VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_seat_screen_row_number UNIQUE (screen_id, seat_row, seat_number),
    CONSTRAINT fk_seats_screen FOREIGN KEY (screen_id) REFERENCES screens (id)
);

CREATE TABLE bookings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    showing_id BIGINT NOT NULL,
    seat_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    qr_code_url VARCHAR(255) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    validated BIT NOT NULL DEFAULT b'0',
    validated_at DATETIME(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_bookings_showing FOREIGN KEY (showing_id) REFERENCES showings (id),
    CONSTRAINT fk_bookings_seat FOREIGN KEY (seat_id) REFERENCES seats (id)
);

CREATE INDEX idx_bookings_user_created_at ON bookings (user_id, created_at DESC);
CREATE INDEX idx_bookings_showing_status ON bookings (showing_id, status);

CREATE TABLE payments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    stripe_payment_intent_id VARCHAR(120) NULL,
    method VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES bookings (id)
);

CREATE INDEX idx_payments_intent_id ON payments (stripe_payment_intent_id);

CREATE TABLE resales (
    id BIGINT NOT NULL AUTO_INCREMENT,
    original_booking_id BIGINT NOT NULL,
    new_user_id BIGINT NULL,
    refund_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    listed_at DATETIME(6) NOT NULL,
    sold_at DATETIME(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_resales_original_booking UNIQUE (original_booking_id),
    CONSTRAINT fk_resales_original_booking FOREIGN KEY (original_booking_id) REFERENCES bookings (id),
    CONSTRAINT fk_resales_new_user FOREIGN KEY (new_user_id) REFERENCES users (id)
);

CREATE TABLE reviews (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    movie_id BIGINT NOT NULL,
    booking_id BIGINT NOT NULL,
    rating INT NOT NULL,
    comment TEXT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_review_booking UNIQUE (booking_id),
    CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_reviews_movie FOREIGN KEY (movie_id) REFERENCES movies (id),
    CONSTRAINT fk_reviews_booking FOREIGN KEY (booking_id) REFERENCES bookings (id),
    CONSTRAINT chk_reviews_rating CHECK (rating BETWEEN 1 AND 5)
);

CREATE TABLE staff_assignments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    staff_id BIGINT NOT NULL,
    cinema_id BIGINT NOT NULL,
    task VARCHAR(20) NOT NULL,
    shift_start DATETIME(6) NOT NULL,
    shift_end DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_staff_assignments_staff FOREIGN KEY (staff_id) REFERENCES users (id),
    CONSTRAINT fk_staff_assignments_cinema FOREIGN KEY (cinema_id) REFERENCES cinemas (id)
);
