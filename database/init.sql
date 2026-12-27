-- Only the CREATE DATABASE line is required: Hibernate creates the tables on first start.
CREATE DATABASE IF NOT EXISTS smart_farm_db;
USE smart_farm_db;

CREATE TABLE IF NOT EXISTS crops (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  crop_name VARCHAR(100) NOT NULL,
  season VARCHAR(50) NOT NULL,
  area_in_acres DECIMAL(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS expenses (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  crop_id BIGINT NOT NULL,
  category VARCHAR(20) NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  expense_date DATE NOT NULL,
  description VARCHAR(255),
  FOREIGN KEY (crop_id) REFERENCES crops(id)
);

CREATE TABLE IF NOT EXISTS sales (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  crop_id BIGINT NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  sale_date DATE NOT NULL,
  FOREIGN KEY (crop_id) REFERENCES crops(id)
);
