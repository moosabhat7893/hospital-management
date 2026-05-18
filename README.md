# Hospital Bed Management System

A desktop-based Hospital Bed Management System developed using Java Swing, JDBC, and MySQL. The application helps hospitals manage patient information, bed allocation, and patient treatment history through a user-friendly graphical interface.

The system is designed as a DBMS mini project and demonstrates the integration of Java frontend components with a relational database backend.

---

# Project Overview

The application allows hospital staff to:

* Add and manage patient records
* Allocate beds to patients
* Store patient diagnosis and treatment details
* Track hospital bed history
* Prevent duplicate or overlapping bed assignments
* View and delete patient information

The project uses Java Swing for the graphical user interface and MySQL for database storage.

---

# Technologies Used

* Java
* Java Swing
* JDBC (Java Database Connectivity)
* MySQL Database
* IntelliJ IDEA

---

# Main Functionalities

## Patient Management

The system allows users to add new patients by entering:

* Patient ID
* Name
* Age
* Contact information

Users can also:

* View patient details
* Delete patient records
* Automatically remove related bed and history records when deleting a patient

---

## Bed Management

Hospital beds can be managed through the application by storing:

* Bed ID
* Bed Number
* Bed Type
* Assigned Patient ID

This module helps track which patient is assigned to which bed.

---

## Patient History Management

The history module stores:

* Diagnosis details
* Treatment information
* Admission date
* Discharge date

The system also checks for overlapping bed usage to prevent multiple patients from being assigned the same bed during the same date range.

---

## Bed History Tracking

Users can search using a Bed ID to:

* View all previous patient assignments
* Track diagnosis and treatment history associated with the bed
* Monitor bed usage over time

---

# User Interface

The application uses a tab-based interface for easy navigation.

The interface includes:

* Add Patient tab
* View Patient tab
* Add Bed Information tab
* Add History tab
* View Bed History tab

The system also displays output messages for:

* Successful operations
* Validation errors
* SQL errors
* Missing input fields

---

# Database Integration

The project connects to a MySQL database using JDBC.

The database stores:

* Patient records
* Bed information
* Hospital history records

The backend handles:

* SQL queries
* Insert operations
* Delete operations
* Data retrieval
* Relationship management between tables

---

# Validation Features

The application includes several validation mechanisms such as:

* Empty field checking
* Integer validation for IDs and age
* SQL exception handling
* Prevention of duplicate bed allocation during overlapping dates

---

# Learning Outcomes

This project demonstrates:

* Java GUI development using Swing
* Database connectivity using JDBC
* SQL query execution
* Event-driven programming
* Exception handling
* CRUD operations
* Relational database design

---

# Future Improvements

Possible enhancements for the project include:

* Login and authentication system
* Better UI design
* Doctor and staff management
* Real-time bed availability tracking
* Search and filtering options
* Report generation
* Cloud database integration

---

# Conclusion

The Hospital Bed Management System is a simple yet effective Java-based application that demonstrates how database systems can be integrated with desktop applications to solve real-world hospital management problems. The project provides practical experience in Java programming, GUI design, and database management.
