package com.intellect.parichay.controller;

import com.intellect.parichay.dto.CharacterValidationRequest;
import com.intellect.parichay.dto.CharacterValidationResponse;
import com.intellect.parichay.dto.GrammarCorrectionRequest;
import com.intellect.parichay.dto.GrammarCorrectionResponse;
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

    /**
     * Validates a fictional character based on name and reason.
     *
     * @param request The request containing the character name and the user's reason for choosing it.
     * @return ResponseEntity containing the validation result (status and reason).
     */
    @PostMapping("/validate-character")
    public ResponseEntity<CharacterValidationResponse> validateCharacter(@Valid @RequestBody CharacterValidationRequest request) {
        System.out.println("ValidationController: Received request for " + request.getName());
        CharacterValidationResponse response = validationService.validateCharacter(request.getName(), request.getReason());
        System.out.println("ValidationController: Sending response " + response.getStatus());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/correct-grammar")
    public ResponseEntity<GrammarCorrectionResponse> correctGrammar(@Valid @RequestBody GrammarCorrectionRequest request) {
        String corrected = validationService.correctText(request.getText());
        return ResponseEntity.ok(new GrammarCorrectionResponse(corrected));
    }
}
