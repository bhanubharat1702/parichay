# Savepoint 5: Admin Dashboard Template Download

## Overview
This savepoint marks the implementation of the "Download with Template" feature in the Admin Dashboard. The system now generates employee cards (JPG/PDF) by overlaying user data onto a specific background template image (`template.jpg`), matching the design requirements.

## Changes Implemented

### 1. Frontend - Admin Dashboard
- **HTML Structure (`admin-dashboard.component.html`)**: 
  - Refactored the hidden `#parichay-card` element.
  - Removed the hardcoded layout and replaced it with a structure designed to overlay data on a background image.
  - Added specific classes for positioning text (Name, Contact Info, Skills, etc.) exactly over the template placeholders.

- **CSS Styling (`admin-dashboard.component.css`)**:
  - Added `.parichay-card` styles to use `assets/template.jpg` as the background.
  - Used absolute positioning (`top`, `left`) to place employee details (Photo, Name, Family, Education, etc.) in the correct coordinates relative to the 1920x1080 template.
  - Added `-webkit-print-color-adjust: exact` to ensure the background image is included during the export process.

- **Logic (`admin-dashboard.component.ts`)**:
  - Updated `html2canvas` configuration:
    - Enabled `useCORS: true` to handle image loading correctly.
    - Enabled `allowTaint: true` and `logging: true` for better debugging and rendering reliability.
    - Removed the white background setting to allow the template image to show through.

### 2. Assets
- Added a placeholder `template.jpg` to `frontend/src/assets/`.
- **CRITICAL ACTION REQUIRED**: The user must manually replace `frontend/src/assets/template.jpg` with the actual high-resolution design file to remove the "920x1080" placeholder text.

## Current Status
- **Backend**: Running on `http://localhost:8080`
- **Frontend**: Running on `http://localhost:4200`
- **Functionality**: Admins can select an approved user and download their profile as a JPG or PDF. The output will look like the official Parichay card.
