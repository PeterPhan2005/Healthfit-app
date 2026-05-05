package com.fitness.mealservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;
import java.util.Set;
import java.util.HashSet;

@Entity
@Table(name = "meals")
@Data
@NoArgsConstructor
public class Meal {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID mealId;
    
    private String name;
    private String description;
    private Double calories;
    private Double protein;
    private Double carbs;
    private Double fat;
    
    @Enumerated(EnumType.STRING)
    private MealCategory category;
    
    private String imageUrl;
    
    // Field mới: Đánh dấu đây là nguyên liệu cơ bản
    // Nếu true: Các chỉ số macro (calo, protein...) là tính trên 100g (hoặc 100ml)
    // Nếu false: Tính trên 1 suất ăn (serving)
    private Boolean isIngredient;
    
    // Đơn vị hiển thị cho user hiểu (VD: "gram", "ml", "bát", "đĩa")
    private String unit;
    
    // Chất xơ (fiber)
    private Double fiber;
    
    // [NEW] Loại bữa ăn
    @Enumerated(EnumType.STRING)
    private MealType type;
    
    // [NEW] Tags cho meal diversity (NOODLE, RICE, BEEF, CHICKEN, FISH, SOUP, DRY)
    @ElementCollection
    @CollectionTable(name = "meal_tags", joinColumns = @JoinColumn(name = "meal_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();
    
    public enum MealCategory {
        HIGH_CARB,      // Nguồn Tinh bột (Cơm, Phở, Khoai)
        LOW_CARB,       // Nguồn Protein/Fat (Thịt, Cá)
        BALANCED,       // Cân bằng
        FIBER_SOURCE    // Nguồn chất xơ (Rau, Củ, Quả ít đường)
    }
    
    public enum MealType {
        BREAKFAST,  // Bữa sáng (Phở, Bún, Yến mạch...)
        MAIN_DISH,  // Bữa chính Trưa/Tối (Cơm, Thịt, Rau...)
        SNACK,      // Bữa phụ (Sữa chua, Hoa quả, Whey...)
        SIDE_DISH   // Món ăn kèm (Canh, Salad...)
    }
}
