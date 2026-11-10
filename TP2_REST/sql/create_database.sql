CREATE DATABASE IF NOT EXISTS employee_schema CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE employee_schema;

CREATE TABLE IF NOT EXISTS employee (
    emp_id     INT NOT NULL AUTO_INCREMENT,
    first_name VARCHAR(45) DEFAULT NULL,
    last_name  VARCHAR(45) DEFAULT NULL,
    email_id   VARCHAR(45) DEFAULT NULL,
    PRIMARY KEY (emp_id)
);
