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
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intellect.parichay.dto.CharacterValidationResponse;
import com.intellect.parichay.model.FictionalCharacter;
import com.intellect.parichay.repository.FictionalCharacterRepository;

/**
 * Service for handling AI-based validation and correction tasks.
 * Uses OpenRouter API to interact with LLMs (e.g., Mistral, Gemma).
 */
@Service
public class ValidationService {

    @Value("${openrouter.api.key}")
    private String apiKey;

    @Value("${openrouter.api.url}")
    private String apiUrl;
    
    @Value("${openrouter.model}")
    private String apiModel;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final FictionalCharacterRepository repository;

    public ValidationService(RestTemplate restTemplate, ObjectMapper objectMapper, FictionalCharacterRepository repository) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.repository = repository;
    }

    /**
     * Checks if a character name is fictional using a database cache and AI fallback.
     * Also checks the grammar of the provided reason.
     *
     * @param name The character name.
     * @param reason The reason provided by the user.
     * @return A response object containing the status (FICTIONAL/NOT_FICTIONAL) and grammar suggestions.
     */
    public CharacterValidationResponse validateCharacter(String name, String reason) {
        String trimmedName = name.trim();
        String grammarSuggestion = null;

        System.out.println("Validating character: " + trimmedName);

        // 1. Validate Reason Grammar (if provided)
        if (reason != null && !reason.trim().isEmpty()) {
            grammarSuggestion = checkGrammar(reason);
        }
        
        // 2. Check DB for Character
        try {
            if (repository.existsByName(trimmedName)) {
                System.out.println("Character found in DB: " + trimmedName);
                return new CharacterValidationResponse("FICTIONAL", grammarSuggestion);
            }
        } catch (Exception e) {
            System.err.println("Database error: " + e.getMessage());
            // Proceed to AI check even if DB fails
        }

        // 3. Call AI API (OpenRouter) for Character Validation
        try {
            String aiResponse = callOpenRouterApi(trimmedName);
            
            // 4. Process Response
            if ("FICTIONAL".equals(aiResponse)) {
                try {
                    repository.save(new FictionalCharacter(trimmedName));
                } catch (Exception e) {
                    System.err.println("Failed to save to DB: " + e.getMessage());
                }
                return new CharacterValidationResponse("FICTIONAL", grammarSuggestion);
            } else if ("NOT_FICTIONAL".equals(aiResponse)) {
                return new CharacterValidationResponse("NOT_FICTIONAL", grammarSuggestion);
            } else {
                // Unexpected response
                return new CharacterValidationResponse("ERROR", "Unexpected AI response");
            }
        } catch (Exception e) {
            // AI Service failed
            System.err.println("AI Service Validation Failed: " + e.getMessage());
            return new CharacterValidationResponse("ERROR", "Validation service unavailable");
        }
    }

    /**
     * Corrects the grammar and punctuation of the provided text.
     * Ensures the meaning is preserved and only the corrected text is returned.
     *
     * @param text The input text to correct.
     * @return The corrected text, or the original text if correction fails.
     */
    public String correctText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return text;
        }
        
        try {
            String prompt = "You are a strict grammar correction tool.\n" +
                            "Task: Correct the grammar and punctuation of the provided text.\n" +
                            "Constraint 1: Do NOT change the meaning.\n" +
                            "Constraint 2: Output ONLY the corrected text. NO explanations. NO notes. NO parentheses.\n" +
                            "Constraint 3: If the sentence is already correct, return it as is.\n" +
                            "Input: \"" + text + "\"";
            
            String content = callAi(prompt);
            
            if (content != null) {
                String trimmed = content.trim();
                
                // Remove quotes if wrapped
                if (trimmed.startsWith("\"") && trimmed.endsWith("\"") && trimmed.length() > 1) {
                    trimmed = trimmed.substring(1, trimmed.length() - 1);
                }
                
                // Remove "Sentence: " prefix
                if (trimmed.startsWith("Sentence: ")) {
                    trimmed = trimmed.substring(10).trim();
                }
                
                // Remove everything after the first newline if it looks like a note
                if (trimmed.contains("\n")) {
                    String[] lines = trimmed.split("\n");
                    // Usually the first line is the sentence
                    if (lines.length > 0 && !lines[0].trim().isEmpty()) {
                        trimmed = lines[0].trim();
                    }
                }
                
                // Remove specific patterns like (Note: ...) or Note: ...
                if (trimmed.contains("(Note:")) {
                    trimmed = trimmed.substring(0, trimmed.indexOf("(Note:")).trim();
                }
                if (trimmed.contains("Note:")) {
                    trimmed = trimmed.substring(0, trimmed.indexOf("Note:")).trim();
                }

                return trimmed;
            }
            return text; 
        } catch (Exception e) {
            System.err.println("Grammar correction failed: " + e.getMessage());
            return text; 
        }
    }

    private String checkGrammar(String text) {
        try {
            String prompt = "Correct the grammar and punctuation of the following sentence.\nDo not change the meaning.\nReturn only the corrected sentence.\nSentence: \"" + text + "\"";
            String content = callAi(prompt);
            
            if (content != null) {
                // Remove quotes if the AI wraps the output in quotes
                String trimmed = content.trim();
                if (trimmed.startsWith("\"") && trimmed.endsWith("\"") && trimmed.length() > 1) {
                    trimmed = trimmed.substring(1, trimmed.length() - 1);
                }
                return trimmed;
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null; // Fail silently for grammar check
        }
    }

    private String callOpenRouterApi(String characterName) {
        String prompt = "Is \"" + characterName + "\" a fictional character? Reply with strictly one word: FICTIONAL or NOT_FICTIONAL. Do not include any punctuation or extra text.";
        try {
            String content = callAi(prompt);
            if (content != null) {
                String normalized = content.trim().toUpperCase();
                System.out.println("AI Response Content: " + content);
                if (normalized.contains("NOT_FICTIONAL")) {
                    return "NOT_FICTIONAL";
                } else if (normalized.contains("FICTIONAL")) {
                    return "FICTIONAL";
                } else {
                    // Try to extract if there's extra text
                    if (content.toUpperCase().contains("NOT_FICTIONAL")) return "NOT_FICTIONAL";
                    if (content.toUpperCase().contains("FICTIONAL")) return "FICTIONAL";
                    return normalized.replaceAll("[^A-Z_]", "");
                }
            }
            throw new RuntimeException("AI returned empty response");
        } catch (Exception e) {
            // Propagate the error instead of fallback
            throw new RuntimeException(e.getMessage());
        }
    }

    private String callAi(String prompt) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("HTTP-Referer", "http://localhost:8080"); 
            headers.set("X-Title", "Fictional Character Validator");

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", apiModel);
            // Add stream: false to ensure we get a complete JSON response
            requestBody.put("stream", false); 
            
            Map<String, String> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);
            
            requestBody.put("messages", Collections.singletonList(message));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            System.out.println("Sending AI request to: " + apiUrl);
            
            ResponseEntity<String> response = restTemplate.exchange(apiUrl, HttpMethod.POST, entity, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                // System.out.println("Raw AI Response: " + response.getBody()); // Debug logging
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode choices = root.path("choices");
                if (choices.isArray() && choices.size() > 0) {
                    JsonNode messageNode = choices.get(0).path("message");
                    return messageNode.path("content").asText();
                }
            }
            return null;
        } catch (HttpClientErrorException e) {
            System.err.println("Client Error: " + e.getStatusCode() + " " + e.getResponseBodyAsString());
            // Rethrow so it's caught by the caller
            throw new RuntimeException("AI Client Error: " + e.getStatusCode());
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("AI Error: " + e.getMessage());
        }
    }
}
