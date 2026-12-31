-- ============================================================================
-- Vehicle Service Center Management System (VSCMS)
-- Database Schema (MySQL)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS VehicleServiceCenter;
USE VehicleServiceCenter;

-- 1. Customer Table
CREATE TABLE IF NOT EXISTS Customer (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50),
    phone VARCHAR(15),
    email VARCHAR(50),
    address VARCHAR(100)
);

-- 2. Vehicle Table
CREATE TABLE IF NOT EXISTS Vehicle (
    vehicle_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT,
    vehicle_number VARCHAR(20),
    model_type VARCHAR(50),
    brand VARCHAR(50),
    FOREIGN KEY (customer_id) REFERENCES Customer(customer_id)
);

-- 3. Mechanic Table
CREATE TABLE IF NOT EXISTS Mechanic (
    mechanic_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50),
    phone VARCHAR(15),
    expertise VARCHAR(50)
);

-- 4. Service Table
CREATE TABLE IF NOT EXISTS Service (
    service_id INT PRIMARY KEY AUTO_INCREMENT,
    vehicle_id INT,
    mechanic_id INT,
    service_date DATE,
    service_type VARCHAR(50),
    FOREIGN KEY (vehicle_id) REFERENCES Vehicle(vehicle_id),
    FOREIGN KEY (mechanic_id) REFERENCES Mechanic(mechanic_id)
);

-- 5. SpareParts Table
CREATE TABLE IF NOT EXISTS SpareParts (
    part_id INT PRIMARY KEY AUTO_INCREMENT,
    service_id INT,
    part_name VARCHAR(50),
    quantity INT,
    cost DECIMAL(10,2),
    FOREIGN KEY (service_id) REFERENCES Service(service_id)
);

-- 6. Billing Table
-- Note: bill_date is included here because it is present in the ER diagram,
-- INSERT query, and BillingForm.java. If your existing table lacks bill_date, run:
--   ALTER TABLE Billing ADD COLUMN bill_date DATE;
CREATE TABLE IF NOT EXISTS Billing (
    bill_id INT PRIMARY KEY AUTO_INCREMENT,
    service_id INT,
    total_amount DECIMAL(10,2),
    status VARCHAR(20),
    bill_date DATE,
    FOREIGN KEY (service_id) REFERENCES Service(service_id)
);
