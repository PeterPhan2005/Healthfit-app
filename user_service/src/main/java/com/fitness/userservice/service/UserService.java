package com.fitness.userservice.service;

import com.fitness.userservice.dto.UserProfileRequest;
import com.fitness.userservice.dto.UserProfileResponse;
import com.fitness.userservice.entity.UserProfile;
import com.fitness.userservice.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.Period;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {
    
    @Autowired
    private UserProfileRepository repository;
    
    @Autowired
    private com.fitness.userservice.repository.ProfileHistoryRepository historyRepository;
    
    // Tạo Profile mới (Dành cho Auth Service gọi)
    public UserProfileResponse createProfile(UserProfileRequest request) {
        UserProfile profile = new UserProfile();
        // Set cứng ID được gửi sang từ Auth Service
        profile.setUserId(request.getUserId());
        
        mapRequestToEntity(request, profile);
        
        // Tính toán ban đầu
        if (profile.getHeightCm() != null && profile.getWeightKg() != null) {
            profile.setTdee(calculateTDEE(profile));
        }
        
        UserProfile saved = repository.save(profile);
        return mapToResponse(saved);
    }
    
    // Cập nhật Profile (Dành cho User gọi)
    public UserProfileResponse updateProfile(UserProfileRequest request) {
        UserProfile profile = repository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Profile not found"));
        
        mapRequestToEntity(request, profile);
        
        // Tính lại TDEE mỗi khi update
        profile.setTdee(calculateTDEE(profile));
        
        UserProfile saved = repository.save(profile);
        
        // Auto-log vào history để track progress
        logProfileHistory(saved);
        
        return mapToResponse(saved);
    }
    
    public UserProfileResponse getProfile(String userId) {
        UserProfile profile = repository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return mapToResponse(profile);
    }
    
    // --- Helpers ---
    private void mapRequestToEntity(UserProfileRequest req, UserProfile profile) {
        if(req.getFullName() != null) profile.setFullName(req.getFullName());
        if(req.getGender() != null) profile.setGender(UserProfile.Gender.valueOf(req.getGender()));
        if(req.getDateOfBirth() != null) profile.setDateOfBirth(req.getDateOfBirth());
        if(req.getHeightCm() != null) profile.setHeightCm(req.getHeightCm());
        if(req.getWeightKg() != null) profile.setWeightKg(req.getWeightKg());
        if(req.getActivityLevel() != null) profile.setActivityLevel(UserProfile.ActivityLevel.valueOf(req.getActivityLevel()));
        
        // [NEW LOGIC FOR GOAL]
        if(req.getGoal() != null) {
            try {
                profile.setGoal(UserProfile.FitnessGoal.valueOf(req.getGoal()));
            } catch (IllegalArgumentException e) {
                // Mặc định là MAINTAIN nếu gửi sai
                profile.setGoal(UserProfile.FitnessGoal.MAINTAIN);
            }
        }
        
        // [NEW LOGIC FOR INJURIES]
        if (req.getInjuries() != null) {
            Set<UserProfile.InjuryType> injurySet = req.getInjuries().stream()
                .map(str -> {
                    try {
                        return UserProfile.InjuryType.valueOf(str);
                    } catch (IllegalArgumentException e) {
                        return UserProfile.InjuryType.NONE;
                    }
                })
                .filter(i -> i != UserProfile.InjuryType.NONE)
                .collect(Collectors.toSet());
            profile.setInjuries(injurySet);
        }
        
        // [NEW LOGIC FOR TRAINING LOCATION]
        if (req.getTrainingLocation() != null) {
            try {
                profile.setTrainingLocation(UserProfile.TrainingLocation.valueOf(req.getTrainingLocation()));
            } catch (IllegalArgumentException e) {
                // Mặc định là HOME_NO_EQUIPMENT nếu gửi sai
                profile.setTrainingLocation(UserProfile.TrainingLocation.HOME_NO_EQUIPMENT);
            }
        }
    }
    
    private double calculateTDEE(UserProfile user) {
        // Nếu thiếu dữ liệu thì trả về 0 hoặc mặc định
        if(user.getDateOfBirth() == null || user.getWeightKg() == null || 
           user.getHeightCm() == null || user.getActivityLevel() == null) 
            return 0.0;
        
        int age = Period.between(user.getDateOfBirth(), LocalDate.now()).getYears();
        
        // Mifflin-St Jeor Equation
        double bmr = (10 * user.getWeightKg()) + (6.25 * user.getHeightCm()) - (5 * age);
        
        if (user.getGender() == UserProfile.Gender.MALE) {
            bmr += 5;
        } else {
            bmr -= 161;
        }
        
        return bmr * user.getActivityLevel().multiplier;
    }
    
    // Cập nhật cân nặng và tự động tính lại TDEE
    public UserProfileResponse updateWeight(String userId, Double newWeight) {
        UserProfile profile = repository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // 1. Cập nhật cân nặng
        profile.setWeightKg(newWeight);
        
        // 2. Tự động tính lại TDEE & BMI ngay lập tức
        profile.setTdee(calculateTDEE(profile));
        
        UserProfile saved = repository.save(profile);
        
        // 3. Auto-log vào history để track
        logProfileHistory(saved);
        
        return mapToResponse(saved);
    }
    
    // Log profile history (tự động gọi khi update weight)
    private void logProfileHistory(UserProfile profile) {
        LocalDate today = LocalDate.now();
        
        // Check if already logged today
        java.util.Optional<com.fitness.userservice.entity.ProfileHistory> existingOpt = 
            historyRepository.findByUserIdAndDate(profile.getUserId(), today);
        
        com.fitness.userservice.entity.ProfileHistory history;
        if (existingOpt.isPresent()) {
            // Update existing
            history = existingOpt.get();
        } else {
            // Create new
            history = new com.fitness.userservice.entity.ProfileHistory();
            history.setUserId(profile.getUserId());
            history.setDate(today);
        }
        
        // Update values
        history.setWeightKg(profile.getWeightKg());
        history.setTdee(profile.getTdee());
        
        // Calculate BMI
        if (profile.getHeightCm() != null && profile.getWeightKg() != null) {
            double heightM = profile.getHeightCm() / 100.0;
            double bmi = profile.getWeightKg() / (heightM * heightM);
            history.setBmi(Math.round(bmi * 100.0) / 100.0);
        }
        
        historyRepository.save(history);
    }
    
    // Get profile history range (For chart)
    public java.util.List<java.util.Map<String, Object>> getProfileRange(
            String userId, LocalDate from, LocalDate to) {
        java.util.List<com.fitness.userservice.entity.ProfileHistory> histories = 
            historyRepository.findByUserIdAndDateBetween(userId, from, to);
        
        // Convert to chart-friendly format
        java.util.List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();
        
        for (com.fitness.userservice.entity.ProfileHistory h : histories) {
            java.util.Map<String, Object> point = new java.util.HashMap<>();
            point.put("date", h.getDate());
            point.put("weight", h.getWeightKg());
            point.put("tdee", Math.round(h.getTdee()));
            point.put("bmi", h.getBmi());
            result.add(point);
        }
        
        return result;
    }
    
    private UserProfileResponse mapToResponse(UserProfile entity) {
        UserProfileResponse res = new UserProfileResponse();
        res.setUserId(entity.getUserId());
        res.setFullName(entity.getFullName());
        
        // Map basic profile fields
        if (entity.getGender() != null) {
            res.setGender(entity.getGender().name());
        }
        if (entity.getDateOfBirth() != null) {
            res.setDateOfBirth(entity.getDateOfBirth().toString());
        }
        res.setHeightCm(entity.getHeightCm());
        res.setWeightKg(entity.getWeightKg());
        
        if(entity.getTdee() != null) 
            res.setTdee(Math.round(entity.getTdee() * 100.0) / 100.0);
        
        if (entity.getHeightCm() != null && entity.getWeightKg() != null) {
            double heightM = entity.getHeightCm() / 100;
            double bmi = entity.getWeightKg() / (heightM * heightM);
            res.setBmi(Math.round(bmi * 100.0) / 100.0);
            
            if(bmi < 18.5) res.setMessage("Thiếu cân");
            else if(bmi < 24.9) res.setMessage("Bình thường");
            else res.setMessage("Thừa cân");
        }
        
        // [NEW MAPPING]
        if (entity.getGoal() != null) {
            res.setGoal(entity.getGoal().name());
        }
        if (entity.getActivityLevel() != null) {
            res.setActivityLevel(entity.getActivityLevel().name());
        }
        
        // [NEW MAPPING FOR INJURIES]
        if (entity.getInjuries() != null && !entity.getInjuries().isEmpty()) {
            res.setInjuries(entity.getInjuries().stream()
                .map(Enum::name)
                .collect(Collectors.toSet()));
        }
        
        // [NEW MAPPING FOR TRAINING LOCATION]
        if (entity.getTrainingLocation() != null) {
            res.setTrainingLocation(entity.getTrainingLocation().name());
        }
        
        return res;
    }
}
