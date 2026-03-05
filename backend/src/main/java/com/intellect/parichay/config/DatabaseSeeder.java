package com.intellect.parichay.config;

import com.intellect.parichay.model.Admin;
import com.intellect.parichay.model.Employee;
import com.intellect.parichay.repository.AdminRepository;
import com.intellect.parichay.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
public class DatabaseSeeder {

    @Bean
    CommandLineRunner initDatabase(EmployeeRepository employeeRepository, AdminRepository adminRepository) {
        return args -> {
            // Seed Admin
            if (adminRepository.count() == 0) {
                Admin admin = new Admin();
                admin.setUsername("admin");
                admin.setPassword("admin");
                adminRepository.save(admin);
                System.out.println("Admin user created: admin/admin");
            }

            // Test data generation commented out to keep database clean
            /*
            if (employeeRepository.count() > 0) {
                return; // DB already populated
            }

            List<Employee> employees = Arrays.asList(
                createEmployee("Rahul Sharma", "rahul.s@intellectdesign.com", "PENDING"),
                createEmployee("Priya Singh", "priya.s@intellectdesign.com", "APPROVED"),
                createEmployee("Amit Patel", "amit.p@intellectdesign.com", "REJECTED"),
                createEmployee("Sneha Gupta", "sneha.g@intellectdesign.com", "PENDING"),
                createEmployee("Vikram Malhotra", "vikram.m@intellectdesign.com", "PENDING"),
                createEmployee("Anjali Verma", "anjali.v@intellectdesign.com", "APPROVED"),
                createEmployee("Rohan Das", "rohan.d@intellectdesign.com", "REJECTED"),
                createEmployee("Kavita Reddy", "kavita.r@intellectdesign.com", "PENDING"),
                createEmployee("Arjun Nair", "arjun.n@intellectdesign.com", "PENDING"),
                createEmployee("Meera Iyer", "meera.i@intellectdesign.com", "APPROVED"),
                createEmployee("Suresh Kumar", "suresh.k@intellectdesign.com", "PENDING"),
                createEmployee("Neha Kapoor", "neha.k@intellectdesign.com", "REJECTED")
            );

            employeeRepository.saveAll(employees);
            System.out.println("Test data populated: " + employees.size() + " employees.");
            */
        };
    }

    private Employee createEmployee(String name, String email, String status) {
        Employee emp = new Employee();
        emp.setFullName(name);
        emp.setEmail(email);
        emp.setPersonalEmail(email.replace("@intellectdesign.com", "@gmail.com"));
        emp.setPhoneNumber("9876543210");
        emp.setCity("Mumbai");
        emp.setState("Maharashtra");
        emp.setStatus(status);
        
        // Dummy data for required fields
        emp.setDegree("B.Tech");
        emp.setSpecialization("Computer Science");
        emp.setCollege("IIT Bombay");
        emp.setGraduationCity("Mumbai");
        emp.setFamilyMembersCount(4);
        emp.setNativeCity("Pune");
        emp.setCurrentCity("Mumbai");
        emp.setBiggestAchievement("Completed 100km marathon");
        emp.setFictionalCharacter("Iron Man");
        emp.setFictionalCharacterReason("Innovation");
        emp.setLinkedinUrl("https://linkedin.com/in/" + name.replace(" ", "").toLowerCase());
        
        return emp;
    }
}
