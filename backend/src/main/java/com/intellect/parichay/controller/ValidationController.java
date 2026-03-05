package com.intellect.parichay.controller;

import com.intellect.parichay.dto.CharacterValidationRequest;
import com.intellect.parichay.dto.CharacterValidationResponse;
import com.intellect.parichay.service.ValidationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ValidationController {

    private final ValidationService validationService;

    public ValidationController(ValidationService validationService) {
        this.validationService = validationService;
    }

    @PostMapping("/validate-character")
    public ResponseEntity<CharacterValidationResponse> validateCharacter(@Valid @RequestBody CharacterValidationRequest request) {
        System.out.println("ValidationController: Received request for " + request.getName());
        CharacterValidationResponse response = validationService.validateCharacter(request.getName(), request.getReason());
        System.out.println("ValidationController: Sending response " + response.getStatus());
        return ResponseEntity.ok(response);
    }
}
