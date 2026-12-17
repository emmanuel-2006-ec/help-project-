-- Police Station Daily Operations & Case Management System
-- Database Developer: Wanangwa Tembo
-- Target DBMS: MySQL 8.x

CREATE DATABASE IF NOT EXISTS police_ops CHARACTER SET utf8mb4;
USE police_ops;

CREATE TABLE IF NOT EXISTS users (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  username   VARCHAR(50)  UNIQUE NOT NULL,
  password   VARCHAR(100) NOT NULL,
  full_name  VARCHAR(100) NOT NULL,
  role       VARCHAR(60)  NOT NULL,
  badge_no   VARCHAR(30)
);

CREATE TABLE IF NOT EXISTS ob_entries (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  ob_number        VARCHAR(30)  UNIQUE NOT NULL,
  incident_date    VARCHAR(40),
  reporter_name    VARCHAR(100),
  reporter_phone   VARCHAR(40),
  location         VARCHAR(150),
  category         VARCHAR(60),
  description      TEXT,
  officer_assigned VARCHAR(100),
  status           VARCHAR(40)
);

CREATE TABLE IF NOT EXISTS cases (
  id                 INT AUTO_INCREMENT PRIMARY KEY,
  case_number        VARCHAR(30)  UNIQUE NOT NULL,
  ob_number          VARCHAR(30),
  title              VARCHAR(150),
  crime_type         VARCHAR(60),
  priority           VARCHAR(30),
  status             VARCHAR(50),
  lead_investigator  VARCHAR(100),
  opened_date        VARCHAR(30),
  updated_date       VARCHAR(30)
);

CREATE TABLE IF NOT EXISTS suspects (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  full_name       VARCHAR(100),
  alias           VARCHAR(80),
  age             INT,
  gender          VARCHAR(20),
  address         VARCHAR(150),
  phone           VARCHAR(40),
  case_number     VARCHAR(30),
  custody_status  VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS evidence (
  id                INT AUTO_INCREMENT PRIMARY KEY,
  evidence_code     VARCHAR(30)  UNIQUE NOT NULL,
  evidence_type     VARCHAR(50),
  case_number       VARCHAR(30),
  description       TEXT,
  collected_by      VARCHAR(100),
  collected_date    VARCHAR(30),
  storage_location  VARCHAR(100)
);

INSERT IGNORE INTO users (username,password,full_name,role,badge_no) VALUES
('chikondi','admin123','Chikondi Banda','Administrator / Frontend Lead','PS-001'),
('jose','jose123','Jose Phiri','Investigator / Backend Dev','PS-002'),
('wanangwa','wanangwa123','Wanangwa Tembo','Records Officer / Database Dev','PS-003'),
('emmie','emmie123','Emmie Mwale','QA & Documentation Officer','PS-004');
