package com.intellect.parichay.dto;

import jakarta.validation.constraints.NotBlank;

public class CharacterValidationRequest {
    @NotBlank(message = "Name cannot be empty")
    private String name;
    
    private String reason;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
