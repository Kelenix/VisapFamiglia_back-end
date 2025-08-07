
-- --------------------------------------------------
-- VisApp Famiglia - Script de création de base MySQL
-- --------------------------------------------------

CREATE DATABASE IF NOT EXISTS visapp_famiglia;
USE visapp_famiglia;

-- Table : roles
CREATE TABLE roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL
);

-- Table : users
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    birth_date DATE,
    profile_type ENUM('ETUDIANT','PARENT','GARANT','AGENT','STRUCTURE','ADMIN') NOT NULL,
    is_verified BOOLEAN DEFAULT FALSE,
    is_premium BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);


-- Table : user_roles (ManyToMany)
CREATE TABLE user_roles (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id INT,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (role_id) REFERENCES roles(id)
);

-- Table : documents
CREATE TABLE documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BINARY(16),
    type ENUM('CERTIFICAT_LANGUE','ADMISSION','VISA','AUTRE') NOT NULL,
    file_name VARCHAR(255),
    file_path VARCHAR(255),
    file_hash VARCHAR(64),
    size INT,
    is_validated BOOLEAN DEFAULT FALSE,
    validated_by BINARY(16),
    validated_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (validated_by) REFERENCES users(id)
);

-- Table : visa_applications
CREATE TABLE visa_applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BINARY(16),
    language_cert_id BINARY(16),
    admission_doc_id BINARY(16),
    status ENUM('INCOMPLET','EN_ATTENTE','VALIDE','REJETE') NOT NULL,
    updated_by BINARY(16),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (language_cert_id) REFERENCES documents(id),
    FOREIGN KEY (admission_doc_id) REFERENCES documents(id),
    FOREIGN KEY (updated_by) REFERENCES users(id)
);

-- Table : premium_services
CREATE TABLE premium_services (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    price DECIMAL(10,2),
    description TEXT
);

-- Table : user_services
CREATE TABLE user_services (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BINARY(16),
    service_id INT,
    status ENUM('ACTIF','EXPIRE','EN_ATTENTE') NOT NULL,
    subscribed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (service_id) REFERENCES premium_services(id)
);

-- Table : forum_threads
CREATE TABLE forum_threads (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255),
    created_by BINARY(16),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(id)
);

-- Table : forum_posts
CREATE TABLE forum_posts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    thread_id BINARY(16),
    content TEXT,
    created_by BINARY(16),
    is_flagged BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (thread_id) REFERENCES forum_threads(id),
    FOREIGN KEY (created_by) REFERENCES users(id)
);

-- Table : notifications
CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BINARY(16),
    title VARCHAR(100),
    message TEXT,
    type ENUM('INFO','DOCUMENT','RENDEZVOUS','ADMIN') NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Table : student_parent_links
CREATE TABLE student_parent_links (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BINARY(16),
    parent_id BINARY(16),
    validated_by BINARY(16),
    validated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (parent_id) REFERENCES users(id),
    FOREIGN KEY (validated_by) REFERENCES users(id)
);

-- Table : guarantor_requests
CREATE TABLE guarantor_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BINARY(16),
    guarantor_id BINARY(16),
    status ENUM('EN_ATTENTE','ACCEPTE','REJETE') NOT NULL,
    assigned_by BINARY(16),
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (guarantor_id) REFERENCES users(id),
    FOREIGN KEY (assigned_by) REFERENCES users(id)
);

-- Table : audit_logs
CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_id BINARY(16),
    action TEXT,
    resource_type VARCHAR(100),
    resource_id BINARY(16),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (actor_id) REFERENCES users(id)
);

-- Table : countries
CREATE TABLE countries (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100)
);

-- Table : languages
CREATE TABLE languages (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(5),
    name VARCHAR(50)
);
