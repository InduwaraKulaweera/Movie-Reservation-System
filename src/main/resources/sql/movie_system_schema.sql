-- Theater Seats Management Schema

-- Clean up existing tables if needed
DROP TABLE IF EXISTS theater_seats;
DROP TABLE IF EXISTS theaters;

-- Theater Table (equivalent to parking_lots)
CREATE TABLE IF NOT EXISTS theaters (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    theater_name VARCHAR(255) NOT NULL,
    total_seats INTEGER NOT NULL,
    available_seats INTEGER NOT NULL DEFAULT 0,
    theater_status VARCHAR(50) NOT NULL DEFAULT 'AVAILABLE',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_theater_name (theater_name)
);

-- Theater Seats Table (equivalent to parking_slots)
CREATE TABLE theater_seats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    theater_id BIGINT NOT NULL,
    seat_number VARCHAR(50) NOT NULL UNIQUE,
    seat_row VARCHAR(10) NOT NULL,
    seat_column INTEGER NOT NULL,
    seat_type VARCHAR(30) DEFAULT 'REGULAR', -- REGULAR, VIP, COUPLE
    seat_status VARCHAR(20) DEFAULT 'AVAILABLE',
    is_active BOOLEAN DEFAULT TRUE,
    -- Blocking mechanism columns (keeping the same logic)
    is_blocked BOOLEAN DEFAULT FALSE,
    blocked_until TIMESTAMP NULL,
    blocked_by_user_id BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (theater_id) REFERENCES theaters(id) ON DELETE CASCADE,
    FOREIGN KEY (blocked_by_user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Seat Pricing Table
CREATE TABLE IF NOT EXISTS seat_pricing (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    theater_id BIGINT NOT NULL,
    seat_type VARCHAR(30) NOT NULL, -- REGULAR, VIP, COUPLE
    price DECIMAL(10,2) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (theater_id) REFERENCES theaters(id) ON DELETE CASCADE,
    UNIQUE KEY unique_theater_pricing (theater_id, seat_type)
);

-- Insert sample theater data
INSERT INTO theaters (theater_name, total_seats, available_seats, theater_status) VALUES
('Main Theater', 100, 100, 'AVAILABLE');

-- Insert sample theater seats
INSERT INTO theater_seats (theater_id, seat_number, seat_row, seat_column, seat_type) VALUES
-- Regular seats (Row A-E)
('1', 'A1', 'A', 1, 'REGULAR'),
('1', 'A2', 'A', 2, 'REGULAR'),
('1', 'A3', 'A', 3, 'REGULAR'),
('1', 'A4', 'A', 4, 'REGULAR'),
('1', 'A5', 'A', 5, 'REGULAR'),
-- VIP seats (Row F-G)
('1', 'F1', 'F', 1, 'VIP'),
('1', 'F2', 'F', 2, 'VIP'),
('1', 'F3', 'F', 3, 'VIP'),
-- Couple seats (Row H)
('1', 'H1', 'H', 1, 'COUPLE'),
('1', 'H2', 'H', 2, 'COUPLE');

-- Insert sample pricing
INSERT INTO seat_pricing (theater_id, seat_type, price) VALUES
(1, 'REGULAR', 500.00),
(1, 'VIP', 1000.00),
(1, 'COUPLE', 1500.00);