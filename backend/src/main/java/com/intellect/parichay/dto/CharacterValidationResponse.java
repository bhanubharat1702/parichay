package com.intellect.parichay.dto;

public class CharacterValidationResponse {
    private String status;
    private String grammarSuggestion;

    public CharacterValidationResponse(String status) {
        this.status = status;
    }

    public CharacterValidationResponse(String status, String grammarSuggestion) {
        this.status = status;
        this.grammarSuggestion = grammarSuggestion;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getGrammarSuggestion() {
        return grammarSuggestion;
    }

    public void setGrammarSuggestion(String grammarSuggestion) {
        this.grammarSuggestion = grammarSuggestion;
    }
}
