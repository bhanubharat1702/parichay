package com.intellect.parichay.controller;

import com.intellect.parichay.dto.CharacterValidationRequest;
import com.intellect.parichay.dto.CharacterValidationResponse;
import com.intellect.parichay.dto.GrammarCorrectionRequest;
import com.intellect.parichay.dto.GrammarCorrectionResponse;
import com.intellect.parichay.service.ValidationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for handling validation and AI-related operations.
 * Provides endpoints for character validation and grammar correction.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ValidationController {

    private final ValidationService validationService;

    public ValidationController(ValidationService validationService) {
        this.validationService = validationService;
    }

    /**
     * Validates a fictional character based on name and reason using AI.
     * Checks if the character is widely recognized as fictional.
     *
     * @param request The request containing the character name and the user's reason for choosing it.
     * @return ResponseEntity containing the validation result (FICTIONAL/NOT_FICTIONAL/ERROR) and grammar suggestions.
     */
    @PostMapping("/validate-character")
    public ResponseEntity<CharacterValidationResponse> validateCharacter(@Valid @RequestBody CharacterValidationRequest request) {
        System.out.println("ValidationController: Received request for " + request.getName());
        CharacterValidationResponse response = validationService.validateCharacter(request.getName(), request.getReason());
        System.out.println("ValidationController: Sending response " + response.getStatus());
        return ResponseEntity.ok(response);
    }

    /**
     * Corrects the grammar and punctuation of a given text using AI.
     * Designed to improve user input for specific form fields without changing the meaning.
     *
     * @param request The request containing the text to be corrected.
     * @return ResponseEntity containing the corrected text.
     */
    @PostMapping("/correct-grammar")
    public ResponseEntity<GrammarCorrectionResponse> correctGrammar(@Valid @RequestBody GrammarCorrectionRequest request) {
        String corrected = validationService.correctText(request.getText());
        return ResponseEntity.ok(new GrammarCorrectionResponse(corrected));
    }
}
