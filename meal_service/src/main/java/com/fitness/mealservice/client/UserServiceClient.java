package com.fitness.mealservice.client;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class UserServiceClient {
    
    private final RestTemplate restTemplate;
    private final String userServiceUrl;
    
    public UserServiceClient(RestTemplate restTemplate,
                            @Value("${services.user-service.url:http://localhost:8082}") String userServiceUrl) {
        this.restTemplate = restTemplate;
        this.userServiceUrl = userServiceUrl;
    }
    
    public UserProfile getUserProfile() {
        try {
            String url = userServiceUrl + "/api/v1/users/profile";
            
            // Get Authorization header from current request context
            HttpHeaders headers = new HttpHeaders();
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                String authHeader = attributes.getRequest().getHeader("Authorization");
                if (authHeader != null) {
                    headers.set("Authorization", authHeader);
                }
            }
            
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            var response = restTemplate.exchange(url, HttpMethod.GET, entity, UserProfile.class);
            
            return response.getBody() != null ? response.getBody() : getDefaultProfile();
        } catch (Exception e) {
            System.err.println("Failed to fetch user profile: " + e.getMessage());
            return getDefaultProfile();
        }
    }
    
    private UserProfile getDefaultProfile() {
        UserProfile profile = new UserProfile();
        profile.setTdee(2000.0); // Default TDEE
        profile.setGoal("MAINTAIN");
        return profile;
    }
    
    @Data
    public static class UserProfile {
        private String userId;
        private Double tdee;
        private String goal; // LOSE_WEIGHT, GAIN_MUSCLE, MAINTAIN
        private Double weight;
        private Double height;
        private Integer age;
        private String gender;
        
        /**
         * Calculate adjusted TDEE based on goal
         * LOSE_WEIGHT: -500 calories
         * GAIN_MUSCLE: +300 calories
         * MAINTAIN: no change
         */
        public Double getAdjustedTdee() {
            if (tdee == null) return 2000.0;
            
            switch (goal != null ? goal : "MAINTAIN") {
                case "LOSE_WEIGHT":
                    return tdee - 500;
                case "GAIN_MUSCLE":
                    return tdee + 300;
                default:
                    return tdee;
            }
        }
    }
}
