package com.intellect.parichay.service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.intellect.parichay.dto.CharacterValidationResponse;
import com.intellect.parichay.model.FictionalCharacter;
import com.intellect.parichay.repository.FictionalCharacterRepository;

@Service
public class ValidationService {

    private final FictionalCharacterRepository repository;
    private final RestTemplate restTemplate;

    @Value("${openrouter.api.key}")
    private String apiKey;

    @Value("${openrouter.api.url}")
    private String apiUrl;

    @Value("${openrouter.model}")
    private String apiModel;

    public ValidationService(FictionalCharacterRepository repository) {
        this.repository = repository;
        this.restTemplate = new RestTemplate();
    }

    public CharacterValidationResponse validateCharacter(String name, String reason) {
        String trimmedName = name.trim();
        String grammarSuggestion = null;

        // 1. Validate Reason Grammar (if provided)
        if (reason != null && !reason.trim().isEmpty()) {
            grammarSuggestion = checkGrammar(reason);
        }
        
        // 2. Check DB for Character
        if (repository.existsByName(trimmedName)) {
            return new CharacterValidationResponse("FICTIONAL", grammarSuggestion);
        }

        // 3. Call AI API (OpenRouter) for Character Validation
        String aiResponse = callOpenRouterApi(trimmedName);

        // 4. Process Response
        if ("FICTIONAL".equals(aiResponse)) {
            repository.save(new FictionalCharacter(trimmedName));
            return new CharacterValidationResponse("FICTIONAL", grammarSuggestion);
        } else if ("NOT_FICTIONAL".equals(aiResponse)) {
            return new CharacterValidationResponse("NOT_FICTIONAL", grammarSuggestion);
        } else {
            // Fallback for unexpected AI response or error
            throw new RuntimeException("Unexpected AI response: " + aiResponse);
        }
    }

    private String checkGrammar(String text) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("HTTP-Referer", "http://localhost:8080"); 
            headers.set("X-Title", "Fictional Character Validator");

            String prompt = "Check the grammar of the following text: \"" + text + "\". If there are mistakes, provide the corrected version. If it is correct, reply with \"CORRECT\". Do not add any other text.";
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", apiModel);
            
            Map<String, String> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);
            
            requestBody.put("messages", Collections.singletonList(message));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.exchange(apiUrl, HttpMethod.POST, entity, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                List<Map<String, Object>> choices = (List<Map<String, Object>>) body.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, Object> messageObj = (Map<String, Object>) choice.get("message");
                    if (messageObj != null) {
                        String content = (String) messageObj.get("content");
                        if (content != null) {
                            String trimmed = content.trim();
                            if ("CORRECT".equalsIgnoreCase(trimmed) || trimmed.contains("CORRECT")) {
                                return null; // No suggestion needed
                            }
                            return trimmed;
                        }
                    }
                }
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null; // Fail silently for grammar check
        }
    }

    private String callOpenRouterApi(String characterName) {
        try {
            System.out.println("Calling OpenRouter API for: " + characterName);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("HTTP-Referer", "http://localhost:8080"); 
            headers.set("X-Title", "Fictional Character Validator");

            String prompt = "Is \"" + characterName + "\" a fictional character? Reply with strictly one word: FICTIONAL or NOT_FICTIONAL. Do not include any punctuation or extra text.";
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", apiModel);
            
            Map<String, String> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);
            
            requestBody.put("messages", Collections.singletonList(message));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            System.out.println("Sending request to: " + apiUrl);
            System.out.println("Request Body: " + requestBody);

            ResponseEntity<Map> response = restTemplate.exchange(apiUrl, HttpMethod.POST, entity, Map.class);
            
            System.out.println("Response Status: " + response.getStatusCode());
            System.out.println("Response Body: " + response.getBody());

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                List<Map<String, Object>> choices = (List<Map<String, Object>>) body.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, Object> messageObj = (Map<String, Object>) choice.get("message");
                    if (messageObj != null) {
                        String content = (String) messageObj.get("content");
                        if (content != null) {
                            String normalized = content.trim().toUpperCase();
                            System.out.println("AI Response Content: " + content);
                            if (normalized.contains("NOT_FICTIONAL")) {
                                return "NOT_FICTIONAL";
                            } else if (normalized.contains("FICTIONAL")) {
                                return "FICTIONAL";
                            } else {
                                return normalized.replaceAll("[^A-Z_]", "");
                            }
                        }
                    }
                }
            }
            return "ERROR";
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("AI Service Unavailable: " + e.getMessage());
        }
    }
}
