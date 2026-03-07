# Parichay V2

Parichay V2 is a comprehensive web application designed for collecting and managing new employee information at Intellect Design Arena. It streamlines the onboarding process by providing a user-friendly interface for employees to submit their details and a robust admin dashboard for HR to manage approvals and generate ID cards.

It consists of a **Spring Boot** backend for secure data handling and an **Angular 16** frontend for a responsive user experience.

## Project Structure

- `backend/`: Spring Boot application (Java 17/21)
- `frontend/`: Angular application (v16)

## Prerequisites

- Java 17 or higher
- Node.js & npm
- Angular CLI 16
- MySQL Database

## Getting Started

### Database Setup

1. Ensure MySQL is running.
2. Create a database named `parichaydb` (or as configured in `application.properties`).
3. Configure your database credentials in `backend/src/main/resources/application.properties`.

### Backend Setup

1. Navigate to the `backend` directory.
2. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   (Or use `mvn spring-boot:run` if Maven is installed globally)
3. The server will start at `http://localhost:8080`.

### Frontend Setup

1. Navigate to the `frontend` directory.
2. Install dependencies (first time only):
   ```bash
   npm install
   ```
3. Start the development server:
   ```bash
   ng serve
   ```
   (Or `npm start`)
4. The application will be available at `http://localhost:4200`.

## Features

### Employee Portal
- **Home Page**: Welcome screen with information about the Parichay initiative.
- **User Login**: Secure login using official Intellect email addresses.
- **Employee Form**: Comprehensive multi-step form to collect:
  - Personal Details
  - Educational Background
  - Family Information
  - Skills & Achievements
  - **AI-Powered Validation**:
    - **Fictional Character Validation**: Verifies if the chosen character is truly fictional using AI.
    - **Grammar Correction**: Automatically corrects grammar and punctuation for "Biggest Achievement" and "Reason" fields using AI.
- **Image Upload**: Upload profile picture (stored as BLOB in database).

### Admin / HR Portal
- **HR Login**: Secure admin access (Default Credentials - Username: `admin`, Password: `admin`).
- **Dashboard**: High-level view of application stats (Total, Pending, Approved, Rejected).
- **Application Management**:
  - View list of pending approvals.
  - Review detailed employee profiles.
  - Approve or Reject applications with a single click.
  - Bulk actions for efficient management.
- **ID Card Generation**:
  - **Download with Template**: Automatically generates a stylized ID card image or PDF.
  - Uses a custom background template (`frontend/src/assets/template.jpg`).
  - Overlays employee data (Photo, Name, Skills, etc.) onto the template for a professional look.

## Tech Stack

- **Backend**: 
  - Spring Boot 3
  - Spring Data JPA
  - MySQL Database
  - OpenRouter AI API (Mistral/Gemma models)
  - Lombok
- **Frontend**: 
  - Angular 16
  - CSS3
  - html2canvas (for image generation)
  - jspdf (for PDF generation)

## Configuration

### AI Configuration
The application uses OpenRouter for AI features. Configure the API key in `application.properties`:
```properties
openrouter.api.key=YOUR_API_KEY
openrouter.model=mistralai/mixtral-8x7b-instruct
```

### Template Image
The ID card generation uses a background template located at:
`frontend/src/assets/template.jpg`
Replace this file with your custom design (1920x1080 resolution recommended) to update the card look.

## Development Notes
- The project is set up with **Savepoints** (git commits) to track major feature implementations.
- Ensure CORS is handled if running frontend and backend on different domains/ports (already configured for localhost).
