package com.intellect.parichay.controller;

import com.intellect.parichay.dto.EmployeeDTO;
import com.intellect.parichay.model.Employee;
import com.intellect.parichay.repository.EmployeeRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.List;

/**
 * Controller for handling employee-related operations.
 * Provides endpoints for creating, retrieving, updating, and deleting employee records.
 */
@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "http://localhost:4200")
public class EmployeeController {

    private final EmployeeRepository employeeRepository;

    public EmployeeController(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * Creates a new employee record.
     *
     * @param employeeDTO The employee data transfer object containing form details.
     * @return ResponseEntity containing the saved employee or error message.
     */
    @PostMapping
    public ResponseEntity<?> createEmployee(@Valid @RequestBody EmployeeDTO employeeDTO) {
        if (employeeRepository.findByEmail(employeeDTO.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Employee with this email already exists");
        }

        Employee employee = new Employee();
        // Section 1: Personal Details
        employee.setFullName(employeeDTO.getFullName());
        employee.setEmail(employeeDTO.getEmail());
        employee.setPersonalEmail(employeeDTO.getPersonalEmail());
        employee.setPhoneNumber(employeeDTO.getPhoneNumber());
        employee.setCity(employeeDTO.getCity());
        employee.setState(employeeDTO.getState());

        // Section 2: Education Details
        employee.setDegree(employeeDTO.getDegree());
        employee.setSpecialization(employeeDTO.getSpecialization());
        employee.setCollege(employeeDTO.getCollege());
        employee.setGraduationCity(employeeDTO.getGraduationCity());

        // Section 3: Family Background and Skills
        employee.setFamilyMembersCount(employeeDTO.getFamilyMembersCount());
        employee.setFamilyRelations(employeeDTO.getFamilyRelations());
        employee.setNativeCity(employeeDTO.getNativeCity());
        employee.setCurrentCity(employeeDTO.getCurrentCity());
        employee.setTechnicalSkills(employeeDTO.getTechnicalSkills());
        employee.setNonTechnicalSkills(employeeDTO.getNonTechnicalSkills());

        // Section 4: Achievements
        employee.setBiggestAchievement(employeeDTO.getBiggestAchievement());

        // Section 5: Fictional Character
        employee.setFictionalCharacter(employeeDTO.getFictionalCharacter());
        employee.setFictionalCharacterReason(employeeDTO.getFictionalCharacterReason());

        // Section 6: LinkedIn and Profile
        employee.setLinkedinUrl(employeeDTO.getLinkedinUrl());
        
        if (employeeDTO.getProfileImageBase64() != null && !employeeDTO.getProfileImageBase64().isEmpty()) {
            try {
                String base64Image = employeeDTO.getProfileImageBase64();
                if (base64Image.contains(",")) {
                    base64Image = base64Image.split(",")[1];
                }
                employee.setProfileImage(Base64.getDecoder().decode(base64Image));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body("Invalid profile image format");
            }
        } else {
             return ResponseEntity.badRequest().body("Profile image is required");
        }

        Employee savedEmployee = employeeRepository.save(employee);
        return ResponseEntity.ok(savedEmployee);
    }

    /**
     * Retrieves all employees.
     *
     * @return List of all employees.
     */
    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeRepository.findAll());
    }
    
    /**
     * Retrieves an employee by their ID.
     *
     * @param id The ID of the employee.
     * @return The employee if found, otherwise 404 Not Found.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployee(@PathVariable Long id) {
        return employeeRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Retrieves an employee by their email address.
     *
     * @param email The email of the employee.
     * @return The employee if found, otherwise 404 Not Found.
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<Employee> getEmployeeByEmail(@PathVariable String email) {
        return employeeRepository.findByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Updates an existing employee's details.
     *
     * @param id The ID of the employee to update.
     * @param employeeDTO The updated employee details.
     * @return The updated employee object.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmployee(@PathVariable Long id, @Valid @RequestBody EmployeeDTO employeeDTO) {
        return employeeRepository.findById(id).map(employee -> {
            // Section 1: Personal Details
            employee.setFullName(employeeDTO.getFullName());
            // Email is usually not editable, but we can update it if needed or skip it
            // employee.setEmail(employeeDTO.getEmail()); 
            employee.setPersonalEmail(employeeDTO.getPersonalEmail());
            employee.setPhoneNumber(employeeDTO.getPhoneNumber());
            employee.setCity(employeeDTO.getCity());
            employee.setState(employeeDTO.getState());

            // Section 2: Education Details
            employee.setDegree(employeeDTO.getDegree());
            employee.setSpecialization(employeeDTO.getSpecialization());
            employee.setCollege(employeeDTO.getCollege());
            employee.setGraduationCity(employeeDTO.getGraduationCity());

            // Section 3: Family Background and Skills
            employee.setFamilyMembersCount(employeeDTO.getFamilyMembersCount());
            employee.setFamilyRelations(employeeDTO.getFamilyRelations());
            employee.setNativeCity(employeeDTO.getNativeCity());
            employee.setCurrentCity(employeeDTO.getCurrentCity());
            employee.setTechnicalSkills(employeeDTO.getTechnicalSkills());
            employee.setNonTechnicalSkills(employeeDTO.getNonTechnicalSkills());

            // Section 4: Achievements
            employee.setBiggestAchievement(employeeDTO.getBiggestAchievement());

            // Section 5: Fictional Character
            employee.setFictionalCharacter(employeeDTO.getFictionalCharacter());
            employee.setFictionalCharacterReason(employeeDTO.getFictionalCharacterReason());

            // Section 6: LinkedIn and Profile
            employee.setLinkedinUrl(employeeDTO.getLinkedinUrl());
            
            if (employeeDTO.getProfileImageBase64() != null && !employeeDTO.getProfileImageBase64().isEmpty()) {
                try {
                    String base64Image = employeeDTO.getProfileImageBase64();
                    if (base64Image.contains(",")) {
                        base64Image = base64Image.split(",")[1];
                    }
                    employee.setProfileImage(Base64.getDecoder().decode(base64Image));
                } catch (IllegalArgumentException e) {
                    System.err.println("Invalid Base64 image string: " + e.getMessage());
                }
            }
            
            // Reset status to PENDING if it was REJECTED? Or keep it as is?
            // Usually if a user updates a rejected form, it should go back to pending for review.
            if ("REJECTED".equals(employee.getStatus())) {
                employee.setStatus("PENDING");
            }

            return ResponseEntity.ok(employeeRepository.save(employee));
        }).orElse(ResponseEntity.notFound().build());
    }

    /**
     * Updates the status of an employee application (APPROVED/REJECTED/PENDING).
     *
     * @param id The ID of the employee.
     * @param statusMap A map containing the new status.
     * @return The updated employee object.
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody java.util.Map<String, String> statusMap) {
        String status = statusMap.get("status");
        String rejectionReason = statusMap.get("rejectionReason");
        
        if (status == null || (!status.equals("APPROVED") && !status.equals("REJECTED") && !status.equals("PENDING"))) {
            return ResponseEntity.badRequest().body("Invalid status. Allowed: PENDING, APPROVED, REJECTED");
        }
        
        return employeeRepository.findById(id).map(employee -> {
            employee.setStatus(status);
            if ("REJECTED".equals(status) && rejectionReason != null) {
                employee.setRejectionReason(rejectionReason);
            } else if ("APPROVED".equals(status)) {
                employee.setRejectionReason(null); // Clear reason if approved
            }
            return ResponseEntity.ok(employeeRepository.save(employee));
        }).orElse(ResponseEntity.notFound().build());
    }

    /**
     * Deletes an employee record.
     *
     * @param id The ID of the employee to delete.
     * @return 200 OK if deleted, 404 Not Found if not exists.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable Long id) {
        return employeeRepository.findById(id).map(employee -> {
            employeeRepository.delete(employee);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }
    
}
