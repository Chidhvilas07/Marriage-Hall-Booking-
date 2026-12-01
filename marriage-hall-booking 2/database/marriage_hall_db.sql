-- Marriage Hall Booking Management: MySQL script
CREATE DATABASE IF NOT EXISTS marriage_hall_db;
USE marriage_hall_db;

CREATE TABLE IF NOT EXISTS MarriageHallBookings (
    BookingID     INT            NOT NULL AUTO_INCREMENT,
    CustomerName  VARCHAR(100)   NOT NULL,
    HallName      VARCHAR(100)   NOT NULL,
    EventDate     DATE           NOT NULL,
    HallCapacity  INT            NOT NULL,
    RentAmount    DECIMAL(10,2)  NOT NULL,
    BookingStatus VARCHAR(20)    NOT NULL,
    PRIMARY KEY (BookingID),
    CONSTRAINT chk_capacity CHECK (HallCapacity > 50),
    CONSTRAINT chk_rent     CHECK (RentAmount > 0),
    CONSTRAINT chk_status   CHECK (BookingStatus IN ('CONFIRMED','PENDING','CANCELLED'))
);

-- Sample data (optional; dates are in the future)
INSERT INTO MarriageHallBookings (CustomerName, HallName, EventDate, HallCapacity, RentAmount, BookingStatus) VALUES
('Anita Rao',     'Grand Orchid',  '2027-02-14', 400, 150000.00, 'CONFIRMED'),
('Ravi Kumar',    'Royal Palace',  '2027-03-05', 600, 225000.00, 'PENDING'),
('Meena Iyer',    'Jasmine Hall',  '2027-03-20', 250,  90000.00, 'CONFIRMED'),
('Suresh Reddy',  'Grand Orchid',  '2027-04-10', 400, 160000.00, 'CANCELLED'),
('Priya Nair',    'Lotus Banquet', '2027-05-02', 150,  60000.00, 'CONFIRMED');

-- Useful checks
SELECT * FROM MarriageHallBookings;
SELECT * FROM MarriageHallBookings WHERE EventDate BETWEEN '2027-02-01' AND '2027-03-31';
SELECT * FROM MarriageHallBookings WHERE HallCapacity >= 300;
SELECT * FROM MarriageHallBookings WHERE UPPER(BookingStatus) = 'CONFIRMED';

-- ===== Marketplace additions =====
-- (The app also creates/updates these automatically on start.)
CREATE TABLE IF NOT EXISTS Halls (
    HallID       INT           NOT NULL AUTO_INCREMENT,
    HallName     VARCHAR(100)  NOT NULL UNIQUE,
    City         VARCHAR(60)   NOT NULL,
    Address      VARCHAR(200)  NOT NULL,
    Description  VARCHAR(1000),
    Capacity     INT           NOT NULL,
    PricePerDay  DECIMAL(10,2) NOT NULL,
    Amenities    VARCHAR(300),
    ImageUrl     VARCHAR(500),
    OwnerName    VARCHAR(100)  NOT NULL,
    OwnerPhone   VARCHAR(20)   NOT NULL,
    Active       TINYINT(1)    NOT NULL DEFAULT 1,
    PRIMARY KEY (HallID)
);
ALTER TABLE MarriageHallBookings ADD COLUMN HallID INT NULL;
ALTER TABLE MarriageHallBookings ADD COLUMN CustomerPhone VARCHAR(20) NULL;
