-- Create database
CREATE DATABASE IF NOT EXISTS hospital;
USE hospital;

-- Person table
CREATE TABLE IF NOT EXISTS Person (
    PID INT PRIMARY KEY,
    PName VARCHAR(100),
    Age INT,
    Contact VARCHAR(50)
);

-- Bed table
CREATE TABLE IF NOT EXISTS Bed (
    BID INT PRIMARY KEY,
    BNumber INT,
    BType VARCHAR(50),
    PID INT
);

-- History table
CREATE TABLE IF NOT EXISTS History (
    HID INT PRIMARY KEY,
    BID INT,
    PID INT,
    Diagnosis VARCHAR(100),
    Treatment VARCHAR(100),
    FromDate DATE,
    ToDate DATE
);