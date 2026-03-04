package com.intellect.parichay.repository;

import com.intellect.parichay.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Employee entity operations.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    /**
     * Find employee by email.
     * @param email the email to search for
     * @return Optional containing the employee if found
     */
    Optional<Employee> findByEmail(String email);
}
