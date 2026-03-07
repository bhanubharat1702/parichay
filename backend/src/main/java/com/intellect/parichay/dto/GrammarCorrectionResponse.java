package com.intellect.parichay.dto;

public class GrammarCorrectionResponse {
    private String correctedText;

    public GrammarCorrectionResponse(String correctedText) {
        this.correctedText = correctedText;
    }

    public String getCorrectedText() {
        return correctedText;
    }

    public void setCorrectedText(String correctedText) {
        this.correctedText = correctedText;
    }
}
