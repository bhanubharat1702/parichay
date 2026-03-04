# Parichay V2

Parichay V2 is a web application for collecting new employee information at Intellect Design Arena.
It consists of a Spring Boot backend and an Angular 16 frontend.

## Project Structure

- `backend/`: Spring Boot application
- `frontend/`: Angular application

## Prerequisites

- Java 17
- Node.js & npm
- Angular CLI 16

## Getting Started

### Backend

1. Navigate to `backend` directory.
2. Run `mvn spring-boot:run` (or `./mvnw spring-boot:run`).
   - The server will start at `http://localhost:8080`.
   - H2 Console: `http://localhost:8080/h2-console` 
     - JDBC URL: `jdbc:h2:mem:parichaydb`
     - User: `sa`
     - Password: `password`

### Frontend

1. Navigate to `frontend` directory.
2. Run `npm install` (first time).
3. Run `ng serve`.
   - The application will be available at `http://localhost:4200`.

## Features

- **Home Page**: Welcome message and information about Parichay.
- **User Login**: Login using Intellect email.
- **Employee Form**: Collects employee details (First Name, Last Name, Designation, Department, etc.).
- **HR Login**: Admin access (Username: `admin`, Password: `admin`).
- **Admin Dashboard**: View and print employee records.

## Tech Stack

- **Backend**: Spring Boot 3, Spring Data JPA, H2 Database, Lombok.
- **Frontend**: Angular 16, CSS.
