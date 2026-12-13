CREATE DATABASE IF NOT EXISTS fixkarachi_db;
USE fixkarachi_db;

CREATE TABLE IF NOT EXISTS complaints (
    id INT AUTO_INCREMENT PRIMARY KEY,
    citizen_name VARCHAR(100),
    area VARCHAR(80),
    category VARCHAR(80),
    description TEXT,
    before_image_path VARCHAR(255),
    after_image_path VARCHAR(255),
    urgency_score INT,
    priority_level VARCHAR(20),
    ai_summary VARCHAR(255),
    recommended_responder VARCHAR(120),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    solver_name VARCHAR(100),
    solver_role VARCHAR(60),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    solved_at TIMESTAMP NULL
);
