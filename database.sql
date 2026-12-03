-- ==========================================================
-- Hostel Management System - MySQL Database Setup & Sample Data
-- ==========================================================

-- 1. Create the database (Spring Boot will also auto-create it)
CREATE DATABASE IF NOT EXISTS hostel_db;
USE hostel_db;

-- Note: Spring Data JPA (hibernate.ddl-auto=update) automatically creates:
--   1. hostel_students
--   2. rooms
--   3. fee_payments
-- Run the sample INSERT statements below AFTER starting Spring Boot once.

-- 2. Sample Rooms
INSERT INTO rooms (room_number, room_type, room_capacity, floor, description)
VALUES
    ('A-101', 'Double', 2, '1st Floor', 'Non-AC, Attached Bath'),
    ('A-102', 'Double', 2, '1st Floor', 'AC, Balcony'),
    ('B-201', 'Triple', 3, '2nd Floor', 'Wi-Fi, Study Desks'),
    ('B-202', 'Single', 1, '2nd Floor', 'AC, Private Room');

-- 3. Sample Student Records
INSERT INTO hostel_students (student_name, room_number, admission_date, total_fees, fees_paid, pending_fees)
VALUES
    ('Aarav Sharma', 'A-101', '2026-01-15', 50000.00, 50000.00, 0.00),
    ('Priya Nair', 'A-102', '2026-02-10', 50000.00, 30000.00, 20000.00),
    ('Rohan Verma', 'A-101', '2026-03-05', 50000.00, 25000.00, 25000.00),
    ('Sneha Patel', 'B-201', '2026-06-20', 55000.00, 55000.00, 0.00),
    ('Karthik Reddy', 'B-202', '2026-07-01', 60000.00, 40000.00, 20000.00);
