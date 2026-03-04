package com.intellect.parichay.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;
import java.util.ArrayList;

/**
 * Entity class representing an Employee with comprehensive details.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Section 1: Personal Details
    @NotBlank(message = "Full name is required")
    private String fullName;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required") // This is the official email used for login
    @Column(unique = true)
    private String email;

    @Email(message = "Invalid personal email format")
    private String personalEmail;

    private String phoneNumber;
    private String city;
    private String state;

    // Section 2: Education Details
    private String degree;
    private String specialization;
    private String college;
    private String graduationCity;

    // Section 3: Family Background and Skills
    private Integer familyMembersCount;

    @ElementCollection
    @CollectionTable(name = "employee_family_relations", joinColumns = @JoinColumn(name = "employee_id"))
    @Column(name = "relation")
    private List<String> familyRelations = new ArrayList<>();

    private String nativeCity;
    private String currentCity;

    @ElementCollection
    @CollectionTable(name = "employee_technical_skills", joinColumns = @JoinColumn(name = "employee_id"))
    @Column(name = "skill")
    private List<String> technicalSkills = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "employee_non_technical_skills", joinColumns = @JoinColumn(name = "employee_id"))
    @Column(name = "skill")
    private List<String> nonTechnicalSkills = new ArrayList<>();

    // Section 4: Achievements
    @Column(length = 1000)
    private String biggestAchievement;

    // Section 5: Fictional Character
    private String fictionalCharacter;
    private String fictionalCharacterReason;

    // Section 6: LinkedIn and Profile
    private String linkedinUrl;

    @Lob
    @Column(length = 1000000) // Large object for image data
    private byte[] profileImage;

    // Status: PENDING, APPROVED, REJECTED
    @Column(nullable = false)
    private String status = "PENDING";

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPersonalEmail() { return personalEmail; }
    public void setPersonalEmail(String personalEmail) { this.personalEmail = personalEmail; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }

    public String getGraduationCity() { return graduationCity; }
    public void setGraduationCity(String graduationCity) { this.graduationCity = graduationCity; }

    public Integer getFamilyMembersCount() { return familyMembersCount; }
    public void setFamilyMembersCount(Integer familyMembersCount) { this.familyMembersCount = familyMembersCount; }

    public List<String> getFamilyRelations() { return familyRelations; }
    public void setFamilyRelations(List<String> familyRelations) { this.familyRelations = familyRelations; }

    public String getNativeCity() { return nativeCity; }
    public void setNativeCity(String nativeCity) { this.nativeCity = nativeCity; }

    public String getCurrentCity() { return currentCity; }
    public void setCurrentCity(String currentCity) { this.currentCity = currentCity; }

    public List<String> getTechnicalSkills() { return technicalSkills; }
    public void setTechnicalSkills(List<String> technicalSkills) { this.technicalSkills = technicalSkills; }

    public List<String> getNonTechnicalSkills() { return nonTechnicalSkills; }
    public void setNonTechnicalSkills(List<String> nonTechnicalSkills) { this.nonTechnicalSkills = nonTechnicalSkills; }

    public String getBiggestAchievement() { return biggestAchievement; }
    public void setBiggestAchievement(String biggestAchievement) { this.biggestAchievement = biggestAchievement; }

    public String getFictionalCharacter() { return fictionalCharacter; }
    public void setFictionalCharacter(String fictionalCharacter) { this.fictionalCharacter = fictionalCharacter; }

    public String getFictionalCharacterReason() { return fictionalCharacterReason; }
    public void setFictionalCharacterReason(String fictionalCharacterReason) { this.fictionalCharacterReason = fictionalCharacterReason; }

    public String getLinkedinUrl() { return linkedinUrl; }
    public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }

    public byte[] getProfileImage() { return profileImage; }
    public void setProfileImage(byte[] profileImage) { this.profileImage = profileImage; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
