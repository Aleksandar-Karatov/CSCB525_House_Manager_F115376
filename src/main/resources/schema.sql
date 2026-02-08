CREATE DATABASE IF NOT EXISTS house_manager;
USE house_manager;

CREATE TABLE IF NOT EXISTS companies (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS employees (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    company_id INT,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS buildings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    address VARCHAR(255) NOT NULL,
    floors INT,
    total_apartments INT,
    area DOUBLE,
    common_area DOUBLE,
    employee_id INT,
    fee_per_sqm DOUBLE DEFAULT 0,
    fee_per_elevator_user DOUBLE DEFAULT 0,
    fee_per_pet DOUBLE DEFAULT 0,
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS apartments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    building_id INT,
    number INT,
    area DOUBLE,
    floor INT,
    owner_name VARCHAR(255),
    has_pet BOOLEAN,
    FOREIGN KEY (building_id) REFERENCES buildings(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS residents (
    id INT AUTO_INCREMENT PRIMARY KEY,
    apartment_id INT,
    name VARCHAR(255),
    age INT,
    uses_elevator BOOLEAN,
    FOREIGN KEY (apartment_id) REFERENCES apartments(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    company_id INT,
    employee_id INT,
    building_id INT,
    apartment_id INT,
    amount DOUBLE,
    date DATE,
    FOREIGN KEY (company_id) REFERENCES companies(id),
    FOREIGN KEY (employee_id) REFERENCES employees(id),
    FOREIGN KEY (building_id) REFERENCES buildings(id),
    FOREIGN KEY (apartment_id) REFERENCES apartments(id)
);
