CREATE DATABASE IF NOT EXISTS pvz_network_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE pvz_network_db;

CREATE TABLE IF NOT EXISTS pickup_points (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    city VARCHAR(80) NOT NULL,
    address VARCHAR(200) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    capacity INT NOT NULL DEFAULT 150,
    active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS clients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(30) NOT NULL UNIQUE,
    email VARCHAR(120) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS parcels (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tracking_number VARCHAR(30) NOT NULL UNIQUE,
    pickup_code VARCHAR(10) NOT NULL,
    parcel_type ENUM('STANDARD', 'EXPRESS', 'OVERSIZED') NOT NULL,
    description VARCHAR(200) NOT NULL,
    weight_kg DECIMAL(6,2) NOT NULL,
    declared_value_kzt DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    status ENUM('IN_TRANSIT', 'READY', 'ISSUED', 'RETURNED') NOT NULL DEFAULT 'IN_TRANSIT',
    client_id INT NOT NULL,
    pickup_point_id INT NOT NULL,
    arrived_at DATE NULL,
    storage_days INT NOT NULL DEFAULT 0,
    fee_kzt DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_point_status (pickup_point_id, status),
    CONSTRAINT fk_parcels_client
        FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE RESTRICT,
    CONSTRAINT fk_parcels_pickup_point
        FOREIGN KEY (pickup_point_id) REFERENCES pickup_points(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS parcel_events (
    id INT AUTO_INCREMENT PRIMARY KEY,
    parcel_id INT NOT NULL,
    event_status VARCHAR(40) NOT NULL,
    note VARCHAR(255) NOT NULL,
    event_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_parcel_events_parcel
        FOREIGN KEY (parcel_id) REFERENCES parcels(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
