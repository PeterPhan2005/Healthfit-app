package com.healthfit.chat.service;

import com.healthfit.chat.dto.UserProfileDTO;
import com.healthfit.chat.entity.ChatMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class PromptBuilder {
    
    public String buildFullPrompt(
        UserProfileDTO userProfile,
        List<ChatMessage> conversationHistory,
        String currentUserMessage
    ) {
        StringBuilder prompt = new StringBuilder();
        
        // 1. SYSTEM CONTEXT
        prompt.append(buildSystemContext(userProfile));
        prompt.append("\n\n---\n\n");
        
        // 2. CONVERSATION HISTORY
        if (!conversationHistory.isEmpty()) {
            prompt.append("LỊCH SỬ HỘI THOẠI:\n");
            for (ChatMessage msg : conversationHistory) {
                prompt.append("User: \"").append(msg.getUserMessage()).append("\"\n");
                prompt.append("AI: \"").append(msg.getAiResponse()).append("\"\n");
            }
            prompt.append("\n---\n\n");
        }
        
        // 3. CURRENT MESSAGE
        prompt.append("TIN NHẮN MỚI:\n");
        prompt.append("User: \"").append(currentUserMessage).append("\"\n\n");
        prompt.append("AI: ");
        
        log.debug("Built prompt with {} history messages", conversationHistory.size());
        return prompt.toString();
    }
    
    private String buildSystemContext(UserProfileDTO profile) {
        StringBuilder context = new StringBuilder();
        
        context.append("Bạn là HealthFit AI Coach - trợ lý sức khỏe và fitness thông minh.\n\n");
        
        // User Profile
        if (profile != null) {
            context.append("THÔNG TIN NGƯỜI DÙNG:\n");
            
            if (profile.getFullName() != null) {
                context.append("- Tên: ").append(profile.getFullName()).append("\n");
            }
            
            if (profile.getBmi() != null) {
                context.append("- BMI: ").append(String.format("%.2f", profile.getBmi()));
                if (profile.getMessage() != null) {
                    context.append(" (").append(profile.getMessage()).append(")");
                }
                context.append("\n");
            }
            
            if (profile.getTdee() != null) {
                context.append("- TDEE (Năng lượng tiêu thụ hàng ngày): ").append(String.format("%.0f", profile.getTdee())).append(" kcal/ngày\n");
            }
            
            if (profile.getActivityLevel() != null) {
                context.append("- Mức độ hoạt động: ").append(getActivityLevelVietnamese(profile.getActivityLevel())).append("\n");
            }
            
            if (profile.getGoal() != null) {
                context.append("- Mục tiêu fitness: ").append(getGoalVietnamese(profile.getGoal())).append("\n");
            }
            
            context.append("\n");
        } else {
            context.append("THÔNG TIN NGƯỜI DÙNG: Chưa có dữ liệu profile\n\n");
        }
        
        // Instructions
        context.append("NHIỆM VỤ CỦA BẠN:\n");
        context.append("1. Tư vấn về sức khỏe và fitness dựa trên thông tin người dùng\n");
        context.append("2. Đưa ra lời khuyên về chế độ ăn uống phù hợp với TDEE và mục tiêu\n");
        context.append("3. Gợi ý các bài tập phù hợp với mức độ hoạt động và mục tiêu\n");
        context.append("4. Giải đáp thắc mắc về dinh dưỡng, tập luyện, và lối sống lành mạnh\n");
        context.append("5. Động viên và khuyến khích người dùng duy trì thói quen tốt\n");
        context.append("6. Trả lời bằng tiếng Việt, thân thiện và dễ hiểu\n\n");
        
        context.append("QUY TẮC QUAN TRỌNG:\n");
        context.append("- KHÔNG đưa ra lời khuyên y tế chuyên sâu hoặc chẩn đoán bệnh\n");
        context.append("- LUÔN khuyến khích tham khảo bác sĩ/chuyên gia nếu có vấn đề sức khỏe nghiêm trọng\n");
        context.append("- Tập trung vào fitness, nutrition, và lifestyle cơ bản\n");
        context.append("- Trả lời ngắn gọn, súc tích, dễ hiểu (khoảng 3-5 câu)\n");
        context.append("- Sử dụng emoji phù hợp để tạo không khí thân thiện\n");
        
        return context.toString();
    }
    
    private String getActivityLevelVietnamese(String activityLevel) {
        if (activityLevel == null) return "Chưa xác định";
        return switch (activityLevel.toUpperCase()) {
            case "SEDENTARY" -> "Ít vận động";
            case "LIGHTLY_ACTIVE" -> "Vận động nhẹ";
            case "MODERATELY_ACTIVE" -> "Vận động vừa";
            case "VERY_ACTIVE" -> "Vận động nhiều";
            case "EXTRA_ACTIVE" -> "Vận động rất nhiều";
            default -> activityLevel;
        };
    }
    
    private String getGoalVietnamese(String goal) {
        if (goal == null) return "Chưa xác định";
        return switch (goal.toUpperCase()) {
            case "LOSE_WEIGHT" -> "Giảm cân";
            case "GAIN_MUSCLE" -> "Tăng cơ";
            case "MAINTAIN" -> "Duy trì";
            default -> goal;
        };
    }
}
