CREATE DATABASE IF NOT EXISTS marriage_hall_db;
USE marriage_hall_db;

CREATE TABLE IF NOT EXISTS Halls (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(60) NOT NULL UNIQUE,
    category VARCHAR(60) NOT NULL,
    max_capacity INT NOT NULL,
    base_rent DECIMAL(10, 2) NOT NULL,
    location VARCHAR(100) NOT NULL,
    parking_spaces INT NOT NULL,
    bridal_suites INT NOT NULL,
    air_conditioned BOOLEAN NOT NULL DEFAULT TRUE,
    image_url VARCHAR(255) NOT NULL,
    description VARCHAR(500) NOT NULL,
    amenities_json TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS MarriageHallBookings (
    BookingID INT AUTO_INCREMENT PRIMARY KEY,
    booking_ref VARCHAR(32) NOT NULL UNIQUE,
    CustomerName VARCHAR(100) NOT NULL,
    customer_phone VARCHAR(20) NOT NULL,
    customer_email VARCHAR(120) NOT NULL,
    HallName VARCHAR(100) NOT NULL,
    event_type VARCHAR(40) NOT NULL DEFAULT 'Wedding',
    EventDate DATE NOT NULL,
    time_slot VARCHAR(20) NOT NULL DEFAULT 'FULL_DAY',
    HallCapacity INT NOT NULL,
    expected_guests INT NOT NULL,
    RentAmount DECIMAL(10, 2) NOT NULL,
    catering_package VARCHAR(30) NOT NULL DEFAULT 'NONE',
    decor_tier VARCHAR(30) NOT NULL DEFAULT 'CLASSIC',
    catering_cost DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    decor_cost DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    gst_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    advance_paid DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    balance_due DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    BookingStatus VARCHAR(20) NOT NULL,
    special_requests VARCHAR(500) DEFAULT '',
    created_at VARCHAR(40) NOT NULL,
    updated_at VARCHAR(40) NOT NULL,
    INDEX idx_hall_date (HallName, EventDate),
    INDEX idx_booking_status (BookingStatus),
    INDEX idx_event_date (EventDate)
);
