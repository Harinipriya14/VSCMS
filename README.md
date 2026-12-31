# VSCMS — Vehicle Service Center Management System

A database-focused semester DBMS project built with **MySQL** and a **Java Swing (JDBC)** desktop interface to manage customers, vehicles, mechanics, service records, spare parts usage, and billing in a vehicle service center.

---

## Tech Stack

| Layer | Technology |
| --- | --- |
| Database | MySQL (`VehicleServiceCenter`) |
| Connectivity | JDBC (`mysql-connector-j-9.6.0`) |
| Frontend / UI | Java Swing (Java SE 21) |
| IDE | Eclipse |

---

## ER Diagram

![VSCMS ER Diagram](docs/er-diagram.jpg)

### Relationships Summary
- **Customer — owns — Vehicle (`1:M`)**: One customer can own multiple vehicles.
- **Vehicle — requires — Service (`1:M`)**: One vehicle can undergo multiple service visits.
- **Mechanic — performs — Service (`1:M`)**: One mechanic can handle multiple services.
- **Service — needs — Spare Parts (`M:M` conceptually)**: Implemented in the schema via a foreign key (`SpareParts.service_id` → `Service.service_id`) so each service records the spare parts used.
- **Service — for — Billing (`1:1` conceptually)**: Linked through `Billing.service_id` → `Service.service_id` with `bill_date` recorded on the bill.

---

## Database Schema & SQL Queries

All SQL scripts are also available in [`database/schema.sql`](database/schema.sql) and [`database/sample_data.sql`](database/sample_data.sql).

### 1. Create Database

```sql
CREATE DATABASE VehicleServiceCenter;
USE VehicleServiceCenter;
```

### 2. Table Creation Queries (`CREATE TABLE`)

```sql
CREATE TABLE Customer (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50),
    phone VARCHAR(15),
    email VARCHAR(50),
    address VARCHAR(100)
);

CREATE TABLE Vehicle (
    vehicle_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT,
    vehicle_number VARCHAR(20),
    model_type VARCHAR(50),
    brand VARCHAR(50),
    FOREIGN KEY (customer_id) REFERENCES Customer(customer_id)
);

CREATE TABLE Mechanic (
    mechanic_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50),
    phone VARCHAR(15),
    expertise VARCHAR(50)
);

CREATE TABLE Service (
    service_id INT PRIMARY KEY AUTO_INCREMENT,
    vehicle_id INT,
    mechanic_id INT,
    service_date DATE,
    service_type VARCHAR(50),
    FOREIGN KEY (vehicle_id) REFERENCES Vehicle(vehicle_id),
    FOREIGN KEY (mechanic_id) REFERENCES Mechanic(mechanic_id)
);

CREATE TABLE SpareParts (
    part_id INT PRIMARY KEY AUTO_INCREMENT,
    service_id INT,
    part_name VARCHAR(50),
    quantity INT,
    cost DECIMAL(10,2),
    FOREIGN KEY (service_id) REFERENCES Service(service_id)
);

CREATE TABLE Billing (
    bill_id INT PRIMARY KEY AUTO_INCREMENT,
    service_id INT,
    total_amount DECIMAL(10,2),
    status VARCHAR(20),
    bill_date DATE,
    FOREIGN KEY (service_id) REFERENCES Service(service_id)
);
```

> **Note on `Billing.bill_date`:** `bill_date` is included in `CREATE TABLE Billing` to match the ER diagram, `INSERT` query, and `BillingForm.java`. If your existing `Billing` table does not yet have this column, add it with:
> ```sql
> ALTER TABLE Billing ADD COLUMN bill_date DATE;
> ```

### 3. Sample `INSERT` Queries

```sql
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

-- Additional sample entries
INSERT INTO Customer (name, phone, email, address)
VALUES ('Narmatha', '9857895290', 'nar@example.com', 'West Main Street');

INSERT INTO Vehicle (customer_id, vehicle_number, model_type, brand)
VALUES (LAST_INSERT_ID(), 'TN45CE8115', 'Swift', 'Maruti');
```

> On a fresh database, `LAST_INSERT_ID()` links the vehicle directly to the customer just inserted (in the original local database run, an explicit `customer_id = 3` was used).

### 4. View Table Queries (`SELECT`)

```sql
SELECT * FROM Customer;
SELECT * FROM Vehicle;
SELECT * FROM Mechanic;
SELECT * FROM Service;
SELECT * FROM SpareParts;
SELECT * FROM Billing;
```

### 5. Useful Analytical `JOIN` Queries

```sql
-- Full service history with customer, vehicle, and mechanic details
SELECT s.service_id,
       s.service_date,
       s.service_type,
       c.name AS customer_name,
       v.vehicle_number,
       v.brand,
       m.name AS mechanic_name
FROM Service s
JOIN Vehicle v  ON s.vehicle_id = v.vehicle_id
JOIN Customer c ON v.customer_id = c.customer_id
JOIN Mechanic m ON s.mechanic_id = m.mechanic_id
ORDER BY s.service_date DESC;

-- Total spare parts cost per service
SELECT s.service_id,
       s.service_type,
       COALESCE(SUM(sp.quantity * sp.cost), 0) AS total_parts_cost
FROM Service s
LEFT JOIN SpareParts sp ON s.service_id = sp.service_id
GROUP BY s.service_id, s.service_type;

-- Pending / unpaid bills with customer contact details
SELECT b.bill_id,
       b.bill_date,
       b.total_amount,
       b.status,
       c.name AS customer_name,
       c.phone
FROM Billing b
JOIN Service s  ON b.service_id = s.service_id
JOIN Vehicle v  ON s.vehicle_id = v.vehicle_id
JOIN Customer c ON v.customer_id = c.customer_id
WHERE b.status <> 'Paid';

-- Workload per mechanic
SELECT m.mechanic_id,
       m.name,
       m.expertise,
       COUNT(s.service_id) AS services_handled
FROM Mechanic m
LEFT JOIN Service s ON m.mechanic_id = s.mechanic_id
GROUP BY m.mechanic_id, m.name, m.expertise
ORDER BY services_handled DESC;
```

---

## Schema Reference

| Table | Primary Key | Foreign Keys | Columns |
| --- | --- | --- | --- |
| `Customer` | `customer_id` (`AUTO_INCREMENT`) | — | `name`, `phone`, `email`, `address` |
| `Vehicle` | `vehicle_id` (`AUTO_INCREMENT`) | `customer_id` → `Customer` | `vehicle_number`, `model_type`, `brand` |
| `Mechanic` | `mechanic_id` (`AUTO_INCREMENT`) | — | `name`, `phone`, `expertise` |
| `Service` | `service_id` (`AUTO_INCREMENT`) | `vehicle_id` → `Vehicle`, `mechanic_id` → `Mechanic` | `service_date`, `service_type` |
| `SpareParts` | `part_id` (`AUTO_INCREMENT`) | `service_id` → `Service` | `part_name`, `quantity`, `cost` |
| `Billing` | `bill_id` (`AUTO_INCREMENT`) | `service_id` → `Service` | `total_amount`, `status`, `bill_date` |

### Normalization Overview
- **1NF:** All columns store atomic values; repeating entities such as multiple vehicles per customer or spare parts per service are placed in separate tables.
- **2NF:** Every non-key attribute depends on the full primary key (each table uses a single-column primary key).
- **3NF:** Customer, vehicle, mechanic, spare parts, and billing attributes are separated into distinct tables to avoid transitive dependencies and update anomalies.

---

## Application Modules & SQL Mapping

| Source File | Role | SQL Operations |
| --- | --- | --- |
| `src/DBConnection.java` | Centralized JDBC connection helper & test runner | Loads `db.properties` or env vars (`VSCMS_DB_*`) |
| `src/VSCMSDashboard.java` | Admin login dialog & main dashboard | Opens all module windows; optional background image |
| `src/CustomerForm.java` | Customer registration | `INSERT INTO Customer(...)` |
| `src/VehicleForm.java` | Vehicle registration | `SELECT customer_id FROM Customer`, `INSERT INTO Vehicle(...)` |
| `src/MechanicForm.java` | Mechanic registration | `INSERT INTO Mechanic(...)` |
| `src/ServiceForm.java` | Record a service visit | `SELECT vehicle_id FROM Vehicle`, `SELECT mechanic_id FROM Mechanic`, `INSERT INTO Service(...)` |
| `src/SparePartsForm.java` | Log spare parts used | `SELECT service_id FROM Service`, `INSERT INTO SpareParts(...)` |
| `src/BillingForm.java` | Generate a bill (`bill_id` optional for auto-increment) | `SELECT service_id FROM Service`, `INSERT INTO Billing(...)` |
| `src/ViewDetailsForm.java` | View all 6 tables in a `JTable` with a Back button to return to the dashboard | `SELECT * FROM <table>` (`Customer`, `Vehicle`, `Mechanic`, `Service`, `SpareParts`, `Billing`) |

All `INSERT` operations use parameterized `PreparedStatement` queries, and all database resources are closed via `try-with-resources`.

---

## Project Structure

```text
VSCMS/
├── database/
│   ├── schema.sql          # CREATE DATABASE & CREATE TABLE script
│   └── sample_data.sql     # Sample INSERT & SELECT verification queries
├── docs/
│   └── er-diagram.jpg      # Entity-Relationship diagram
├── src/
│   ├── DBConnection.java
│   ├── VSCMSDashboard.java
│   ├── CustomerForm.java
│   ├── VehicleForm.java
│   ├── MechanicForm.java
│   ├── ServiceForm.java
│   ├── SparePartsForm.java
│   ├── BillingForm.java
│   └── ViewDetailsForm.java
├── db.properties.example   # Configuration template (copy to db.properties)
├── .gitignore
├── .project
└── README.md
```

---

## Getting Started

### Prerequisites
- **Java JDK 21**
- **MySQL Server 8.x**
- **MySQL Connector/J** (`mysql-connector-j-9.6.0.jar` or compatible)
- **Eclipse IDE** (optional)

### 1. Set Up the Database
Run the schema script (and optionally the sample data script) in MySQL Workbench or CLI:

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample_data.sql
```

### 2. Configure Database Credentials (Kept Out of Git)
Copy `db.properties.example` to `db.properties` and enter your local MySQL password:

```powershell
Copy-Item db.properties.example db.properties
```

```properties
db.url=jdbc:mysql://127.0.0.1:3306/VehicleServiceCenter
db.user=root
db.password=YOUR_MYSQL_PASSWORD

# Optional local overrides
admin.user=admin
admin.password=1234
# dashboard.bg=path/to/background.jpg
```

Alternatively, set environment variables `VSCMS_DB_URL`, `VSCMS_DB_USER`, and `VSCMS_DB_PASSWORD`. `db.properties` is listed in `.gitignore`, so your credentials are never committed to GitHub.

### 3. Run the Application

**Option A — Eclipse**
1. Import the project via **File → Import → Existing Projects into Workspace** (press **F5** on the project to refresh if new files do not appear immediately).
2. Add `mysql-connector-j-9.6.0.jar` via **Project Properties → Java Build Path → Libraries**.
3. Run `DBConnection.java` to verify database connectivity.
4. Run `VSCMSDashboard.java` (default demo login: `admin` / `1234`, configurable via `db.properties`).

**Option B — Command Line (Windows PowerShell)**
```powershell
javac -d bin src\*.java
java -cp "bin;path\to\mysql-connector-j-9.6.0.jar" VSCMSDashboard
```

On Linux/macOS, replace `;` with `:` in `-cp`.

---

## Future Improvements
- Auto-calculate `Billing.total_amount` directly from associated `SpareParts` costs and labor charges.
- Move admin authentication from `db.properties` to a database-backed users table with hashed passwords.
- Add edit/delete (update/remove) actions and search/filter controls in `ViewDetailsForm`.
- Add `UNIQUE` constraint on `Vehicle.vehicle_number` and `NOT NULL` / `CHECK` constraints for stricter data integrity.
