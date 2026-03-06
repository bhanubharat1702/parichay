package com.intellect.parichay.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;
import java.util.ArrayList;

@Data
public class EmployeeDTO {
    // Section 1
    @NotBlank(message = "Full name is required")
    private String fullName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    private String personalEmail;
    private String phoneNumber;
    private String city;
    private String state;

    // Section 2
    private String degree;
    private String specialization;
    private String college;
    private String graduationCity;

    // Section 3
    private Integer familyMembersCount;
    private List<String> familyRelations = new ArrayList<>();
    private String nativeCity;
    private String currentCity;
    private List<String> technicalSkills = new ArrayList<>();
    private List<String> nonTechnicalSkills = new ArrayList<>();

    // Section 4
    private String biggestAchievement;

    // Section 5
    private String fictionalCharacter;
    private String fictionalCharacterReason;

    // Section 6
    private String linkedinUrl;
    private String profileImageBase64; // For transferring image as string
    private String status;
    private String rejectionReason;

    // Getters and Setters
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

    public String getProfileImageBase64() { return profileImageBase64; }
    public void setProfileImageBase64(String profileImageBase64) { this.profileImageBase64 = profileImageBase64; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}
