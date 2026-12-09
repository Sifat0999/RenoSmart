CREATE DATABASE IF NOT EXISTS renosmart_db;
USE renosmart_db;

-- Drop tables in reverse dependency order so the script can be re-run safely
DROP TABLE IF EXISTS quotation_items;
DROP TABLE IF EXISTS quotations;
DROP TABLE IF EXISTS rooms;
DROP TABLE IF EXISTS projects;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS materials;
DROP TABLE IF EXISTS services;
DROP TABLE IF EXISTS users;

-- 1. Users (Homeowners and Contractors)
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('HOMEOWNER', 'CONTRACTOR') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Customers (Managed by Contractors)
CREATE TABLE customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    contractor_id INT NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    phone VARCHAR(25),
    email VARCHAR(100),
    address VARCHAR(255),
    FOREIGN KEY (contractor_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 3. Renovation Projects
CREATE TABLE projects (
    project_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    customer_id INT NULL,
    project_name VARCHAR(100) NOT NULL,
    budget DECIMAL(10, 2) NOT NULL,
    status VARCHAR(30) DEFAULT 'Draft',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE SET NULL
);

-- 4. Rooms inside a Project
CREATE TABLE rooms (
    room_id INT AUTO_INCREMENT PRIMARY KEY,
    project_id INT NOT NULL,
    room_name VARCHAR(100) NOT NULL,
    length_m DECIMAL(8, 2) NOT NULL,
    width_m DECIMAL(8, 2) NOT NULL,
    height_m DECIMAL(8, 2) NOT NULL,
    door_area_sqm DECIMAL(8, 2) DEFAULT 0.00,
    window_area_sqm DECIMAL(8, 2) DEFAULT 0.00,
    FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE
);

-- 5. Renovation Services & Labour Rates
CREATE TABLE services (
    service_id INT AUTO_INCREMENT PRIMARY KEY,
    service_name VARCHAR(100) NOT NULL,
    service_type ENUM('PAINTING', 'TILING') NOT NULL,
    labour_rate_per_sqm DECIMAL(10, 2) NOT NULL
);

-- 6. Materials Catalog (Paints and Floor Tiles)
CREATE TABLE materials (
    material_id INT AUTO_INCREMENT PRIMARY KEY,
    category ENUM('WALL_PAINT', 'FLOOR_TILE') NOT NULL,
    material_name VARCHAR(100) NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,       -- Price per litre (paint) or per tile (tiling)
    coverage_rate DECIMAL(8, 2) DEFAULT 0.00, -- m2 per litre (used for painting)
    tile_area_sqm DECIMAL(8, 4) DEFAULT 0.00, -- Area of 1 tile in m2 (used for tiling)
    wastage_percent DECIMAL(5, 2) DEFAULT 0.00
);

-- 7. Saved Quotations
CREATE TABLE quotations (
    quote_id INT AUTO_INCREMENT PRIMARY KEY,
    quote_code VARCHAR(20) NOT NULL UNIQUE,
    project_id INT NOT NULL,
    total_material_cost DECIMAL(10, 2) NOT NULL,
    total_labour_cost DECIMAL(10, 2) NOT NULL,
    grand_total DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE
);

-- 8. Line Items inside a Quotation
CREATE TABLE quotation_items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    quote_id INT NOT NULL,
    room_id INT NOT NULL,
    service_id INT NOT NULL,
    material_id INT NOT NULL,
    coats_or_layers INT DEFAULT 1,
    calculated_quantity DECIMAL(10, 2) NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (quote_id) REFERENCES quotations(quote_id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE,
    FOREIGN KEY (service_id) REFERENCES services(service_id),
    FOREIGN KEY (material_id) REFERENCES materials(material_id)
);

-- ==========================================
-- SEED DATA (Matches Proposal Storyboards)
-- ==========================================

-- Test Accounts (Password for both: 123456)
INSERT INTO users (full_name, email, password_hash, role) VALUES
('Demo Homeowner', 'home@demo.test', '123456', 'HOMEOWNER'),
('Demo Contractor', 'staff@demo.test', '123456', 'CONTRACTOR');

-- Sample Contractor Customer
INSERT INTO customers (contractor_id, customer_name, phone, email, address) VALUES
(2, 'Sample Client', '012-3456789', 'client@demo.test', 'Durian Tunggal, Melaka');

-- Services & Labour Rates
INSERT INTO services (service_name, service_type, labour_rate_per_sqm) VALUES
('Wall Painting', 'PAINTING', 4.00),
('Floor Tiling', 'TILING', 12.00);

-- Materials (Includes the RM 25/L and RM 20/L paints from the proposal example)
INSERT INTO materials (category, material_name, unit_price, coverage_rate, tile_area_sqm, wastage_percent) VALUES
('WALL_PAINT', 'Premium Silk Paint', 25.00, 10.00, 0.0000, 0.00),
('WALL_PAINT', 'Standard B', 20.00, 10.00, 0.0000, 0.00),
('WALL_PAINT', 'Eco Mate Paint', 18.00, 9.00, 0.0000, 0.00),
('FLOOR_TILE', 'Porcelain Glossy 60x60cm', 9.50, 0.00, 0.3600, 10.00),
('FLOOR_TILE', 'Ceramic Classic 30x30cm', 3.20, 0.00, 0.0900, 10.00);

-- Sample Projects & Rooms
INSERT INTO projects (user_id, customer_id, project_name, budget, status) VALUES
(1, NULL, 'Living room', 450.00, 'Draft'),
(2, 1, 'Living room', 450.00, 'Draft');

INSERT INTO rooms (project_id, room_name, length_m, width_m, height_m, door_area_sqm, window_area_sqm) VALUES
(1, 'Living room', 5.00, 4.00, 3.00, 0.00, 0.00),
(2, 'Living room', 5.00, 4.00, 3.00, 0.00, 0.00);