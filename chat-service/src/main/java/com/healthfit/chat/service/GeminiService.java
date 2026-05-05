package com.healthfit.chat.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class GeminiService {
    
    private final Client client;
    
    @Value("${gemini.model}")
    private String model;
    
    @Autowired
    public GeminiService(Client client) {
        this.client = client;
    }

    public String generateResponse(String prompt) {
        try {
            log.debug("Calling Gemini API with model: {}", model);
            
            GenerateContentResponse response = client.models.generateContent(
                model,
                prompt,
                null
            );
            
            String aiResponse = response.text();
            log.debug("Received response from Gemini: {} characters", aiResponse.length());
            
            return aiResponse;
            
        } catch (Exception e) {
            log.error("Failed to call Gemini API: {}", e.getMessage(), e);
            throw new RuntimeException("Không thể kết nối với AI. Vui lòng thử lại sau.", e);
        }
    }
}
