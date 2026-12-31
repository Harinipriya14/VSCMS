-- ============================================================================
-- Vehicle Service Center Management System (VSCMS)
-- Sample Data & Verification Queries (MySQL)
-- ============================================================================

USE VehicleServiceCenter;

INSERT INTO Customer (name, phone, email, address)
VALUES ('John Doe', '9876543210', 'johndoe@example.com', '123 Main Street');

INSERT INTO Mechanic (name, phone, expertise)
VALUES ('Mike Smith', '9123456780', 'Engine Repair');

INSERT INTO Vehicle (customer_id, vehicle_number, model_type, brand)
VALUES (1, 'KA01AB1234', 'Sedan', 'Toyota');

INSERT INTO Service (vehicle_id, mechanic_id, service_date, service_type)
VALUES (LAST_INSERT_ID(), 1, '2026-03-16', 'Oil Change');

INSERT INTO SpareParts (service_id, part_name, quantity, cost)
VALUES (LAST_INSERT_ID(), 'Oil Filter', 1, 500.00);

INSERT INTO Billing (service_id, total_amount, status, bill_date)
VALUES (LAST_INSERT_ID(), 2500.00, 'Paid', '2026-02-28');

-- Additional sample records
INSERT INTO Customer (name, phone, email, address)
VALUES ('Narmatha', '9857895290', 'nar@example.com', 'West Main Street');

INSERT INTO Vehicle (customer_id, vehicle_number, model_type, brand)
VALUES (2, 'TN45CE8115', 'Swift', 'Maruti');

-- View all table records
SELECT * FROM Customer;
SELECT * FROM Vehicle;
SELECT * FROM Mechanic;
SELECT * FROM Service;
SELECT * FROM SpareParts;
SELECT * FROM Billing;
