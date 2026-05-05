package com.fitness.mealservice.controller;

import com.fitness.mealservice.entity.Meal;
import com.fitness.mealservice.entity.Meal.MealCategory;
import com.fitness.mealservice.entity.Meal.MealType;
import com.fitness.mealservice.repository.MealRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/internal/seed")
@RequiredArgsConstructor
public class SeedController {
    private final MealRepository mealRepository;
    
    @PostMapping
    @Transactional
    public String seed() {
        if (mealRepository.count() > 0) return "Database already has data!";
        
        List<Meal> meals = new ArrayList<>();
        
        // 1. NGUỒN PROTEIN (Thịt, Cá, Trứng...) - Category: LOW_CARB
        meals.add(makeIngredient("Ức Gà (Sống)", "Thịt nạc, ít mỡ", 165.0, 31.0, 0.0, 3.6, 0.0, MealCategory.LOW_CARB));
        meals.add(makeIngredient("Ức Gà (Luộc/Hấp)", "Đã chế biến", 165.0, 31.0, 0.0, 3.6, 0.0, MealCategory.LOW_CARB));
        meals.add(makeIngredient("Đùi Gà (Có da)", "Nhiều mỡ hơn", 211.0, 17.0, 0.0, 15.0, 0.0, MealCategory.BALANCED));
        meals.add(makeIngredient("Thịt Bò (Thăn)", "Nạc lưng", 250.0, 26.0, 0.0, 15.0, 0.0, MealCategory.LOW_CARB));
        meals.add(makeIngredient("Thịt Bò (Ba chỉ)", "Nhiều mỡ", 350.0, 15.0, 0.0, 30.0, 0.0, MealCategory.BALANCED));
        meals.add(makeIngredient("Thịt Lợn (Nạc thăn)", "Nạc thăn heo", 143.0, 26.0, 0.0, 3.5, 0.0, MealCategory.LOW_CARB));
        meals.add(makeIngredient("Cá Hồi (Sống)", "Giàu Omega-3", 208.0, 20.0, 0.0, 13.0, 0.0, MealCategory.LOW_CARB));
        meals.add(makeIngredient("Cá Ngừ", "Nạc, ít béo", 130.0, 28.0, 0.0, 1.0, 0.0, MealCategory.LOW_CARB));
        meals.add(makeIngredient("Cá Rô Phi", "Cá trắng phổ biến", 96.0, 20.0, 0.0, 1.7, 0.0, MealCategory.LOW_CARB));
        meals.add(makeIngredient("Tôm Biển", "Giàu đạm", 99.0, 24.0, 0.2, 0.3, 0.0, MealCategory.LOW_CARB));
        meals.add(makeIngredient("Mực Ống", "Hải sản", 92.0, 16.0, 3.0, 1.4, 0.0, MealCategory.LOW_CARB));
        meals.add(makeIngredient("Trứng Gà (Toàn phần)", "1 quả ~ 50g", 155.0, 13.0, 1.1, 11.0, 0.0, MealCategory.BALANCED));
        meals.add(makeIngredient("Lòng Trắng Trứng", "Chỉ lòng trắng", 52.0, 11.0, 0.7, 0.2, 0.0, MealCategory.LOW_CARB));
        meals.add(makeIngredient("Đậu Phụ (Đậu hũ)", "Đạm thực vật", 76.0, 8.0, 1.9, 4.8, 0.3, MealCategory.BALANCED));
        meals.add(makeIngredient("Whey Protein (Bột)", "1 muỗng ~ 30g", 370.0, 75.0, 5.0, 3.0, 0.0, MealCategory.LOW_CARB));
        
        // 2. NGUỒN CARB (Tinh bột) - Category: HIGH_CARB
        meals.add(makeIngredient("Gạo Trắng (Sống)", "Chưa nấu", 360.0, 7.0, 79.0, 0.6, 1.3, MealCategory.HIGH_CARB));
        meals.add(makeIngredient("Cơm Trắng (Nấu chín)", "Đã nấu", 130.0, 2.7, 28.0, 0.3, 0.4, MealCategory.HIGH_CARB));
        meals.add(makeIngredient("Gạo Lứt (Nấu chín)", "Giàu xơ", 110.0, 2.6, 23.0, 0.9, 1.8, MealCategory.HIGH_CARB));
        meals.add(makeIngredient("Yến Mạch (Sống)", "Ngũ cốc", 389.0, 16.9, 66.3, 6.9, 10.6, MealCategory.HIGH_CARB));
        meals.add(makeIngredient("Khoai Lang (Luộc)", "Carb hấp thu chậm", 86.0, 1.6, 20.1, 0.1, 3.0, MealCategory.HIGH_CARB));
        meals.add(makeIngredient("Khoai Tây (Luộc)", "Tinh bột nhanh", 87.0, 1.9, 20.1, 0.1, 1.8, MealCategory.HIGH_CARB));
        meals.add(makeIngredient("Bánh Mì Trắng)", "Lát sandwich", 265.0, 9.0, 49.0, 3.2, 2.7, MealCategory.HIGH_CARB));
        meals.add(makeIngredient("Bánh Mì Đen/Nguyên cám", "Giàu xơ", 250.0, 12.0, 43.0, 3.5, 7.0, MealCategory.HIGH_CARB));
        meals.add(makeIngredient("Bún Tươi", "Làm từ gạo", 110.0, 1.7, 25.7, 0.1, 0.9, MealCategory.HIGH_CARB));
        meals.add(makeIngredient("Phở Tươi (Bánh phở)", "Làm từ gạo", 123.0, 2.0, 28.0, 0.2, 1.0, MealCategory.HIGH_CARB));
        meals.add(makeIngredient("Ngô Ngọt (Luộc)", "Bắp mỹ", 96.0, 3.4, 21.0, 1.5, 2.4, MealCategory.HIGH_CARB));
        meals.add(makeIngredient("Bí Đỏ", "Carb chậm", 26.0, 1.0, 6.5, 0.1, 0.5, MealCategory.HIGH_CARB));
        
        // 3. RAU CỦ (Chất xơ) - Category: FIBER_SOURCE
        meals.add(makeIngredient("Súp Lơ Xanh (Broccoli)", "Nhiều Vitamin", 34.0, 2.8, 7.0, 0.4, 2.6, MealCategory.FIBER_SOURCE));
        meals.add(makeIngredient("Rau Muống", "Phổ biến", 19.0, 3.0, 2.5, 0.3, 2.1, MealCategory.FIBER_SOURCE));
        meals.add(makeIngredient("Cà Chua", "Nấu hoặc sống", 18.0, 0.9, 3.9, 0.2, 1.2, MealCategory.FIBER_SOURCE));
        meals.add(makeIngredient("Dưa Chuột", "Ít calo", 15.0, 0.7, 3.6, 0.1, 0.5, MealCategory.FIBER_SOURCE));
        meals.add(makeIngredient("Xà Lách", "Salad", 15.0, 1.4, 2.9, 0.2, 1.3, MealCategory.FIBER_SOURCE));
        meals.add(makeIngredient("Cà Rốt", "Vitamin A", 41.0, 0.9, 9.6, 0.2, 2.8, MealCategory.FIBER_SOURCE));
        meals.add(makeIngredient("Rau Cải Ngọt", "Rau xanh", 22.0, 1.5, 3.9, 0.3, 1.0, MealCategory.FIBER_SOURCE));
        meals.add(makeIngredient("Đậu Cove (Đậu que)", "Luộc/Xào", 31.0, 1.8, 7.0, 0.1, 2.7, MealCategory.FIBER_SOURCE));
        meals.add(makeIngredient("Nấm Hương", "Nấm", 34.0, 2.2, 6.8, 0.5, 2.5, MealCategory.FIBER_SOURCE));
        meals.add(makeIngredient("Bông Cải Trắng", "Rau họ cải", 25.0, 1.9, 5.0, 0.3, 2.0, MealCategory.FIBER_SOURCE));
        meals.add(makeIngredient("Rau Bina (Spinach)", "Giàu sắt", 23.0, 2.9, 3.6, 0.4, 2.2, MealCategory.FIBER_SOURCE));
        
        // 4. HOA QUẢ (Trái cây) - Category: FIBER_SOURCE hoặc BALANCED
        meals.add(makeIngredient("Chuối", "Năng lượng nhanh", 89.0, 1.1, 22.8, 0.3, 2.6, MealCategory.HIGH_CARB));
        meals.add(makeIngredient("Táo", "Giàu xơ", 52.0, 0.3, 13.8, 0.2, 2.4, MealCategory.FIBER_SOURCE));
        meals.add(makeIngredient("Cam", "Vitamin C", 47.0, 0.9, 11.8, 0.1, 2.4, MealCategory.FIBER_SOURCE));
        meals.add(makeIngredient("Dưa Hấu", "Nhiều nước", 30.0, 0.6, 7.6, 0.2, 0.4, MealCategory.FIBER_SOURCE));
        meals.add(makeIngredient("Bơ (Avocado)", "Chất béo tốt", 160.0, 2.0, 8.5, 14.7, 6.7, MealCategory.LOW_CARB));
        meals.add(makeIngredient("Nho", "Nhiều đường", 69.0, 0.7, 18.1, 0.2, 0.9, MealCategory.HIGH_CARB));
        meals.add(makeIngredient("Thanh Long", "Mát", 60.0, 1.2, 13.0, 0.0, 3.0, MealCategory.FIBER_SOURCE));
        meals.add(makeIngredient("Ổi", "Vitamin C cao", 68.0, 2.6, 14.3, 1.0, 5.4, MealCategory.FIBER_SOURCE));
        
        // 5. CHẤT BÉO & GIA VỊ
        meals.add(makeIngredient("Dầu Oliu", "Dầu tốt", 884.0, 0.0, 0.0, 100.0, 0.0, MealCategory.LOW_CARB));
        meals.add(makeIngredient("Dầu Ăn (Thường)", "Dầu thực vật", 884.0, 0.0, 0.0, 100.0, 0.0, MealCategory.LOW_CARB));
        meals.add(makeIngredient("Bơ Động Vật (Butter)", "Bơ lạt", 717.0, 0.9, 0.1, 81.0, 0.0, MealCategory.LOW_CARB));
        meals.add(makeIngredient("Hạnh Nhân", "Hạt", 579.0, 21.0, 22.0, 50.0, 12.5, MealCategory.BALANCED));
        meals.add(makeIngredient("Lạc (Đậu phộng)", "Hạt", 567.0, 26.0, 16.0, 49.0, 8.5, MealCategory.BALANCED));
        meals.add(makeIngredient("Sốt Mayonnaise", "Sốt béo", 680.0, 1.0, 0.6, 75.0, 0.0, MealCategory.LOW_CARB));
        
        // 6. MÓN ĂN VIỆT NAM (Dish) - Phân loại theo bữa
        
        // BỮA SÁNG (BREAKFAST)
        meals.add(makeDish("Phở Bò Tái", "Món nước truyền thống", 450.0, 25.0, 60.0, 12.0, 2.0, MealCategory.HIGH_CARB, MealType.BREAKFAST, "bát", java.util.Set.of("NOODLE", "BEEF", "SOUP")));
        meals.add(makeDish("Phở Gà", "Thanh đạm hơn", 400.0, 28.0, 55.0, 8.0, 1.5, MealCategory.HIGH_CARB, MealType.BREAKFAST, "bát", java.util.Set.of("NOODLE", "CHICKEN", "SOUP")));
        meals.add(makeDish("Bún Bò Huế", "Đậm đà", 500.0, 30.0, 50.0, 18.0, 2.5, MealCategory.HIGH_CARB, MealType.BREAKFAST, "bát", java.util.Set.of("NOODLE", "BEEF", "SOUP")));
        meals.add(makeDish("Bánh Mì Pate Thịt", "Đầy đủ", 450.0, 18.0, 55.0, 18.0, 3.0, MealCategory.HIGH_CARB, MealType.BREAKFAST, "cái", java.util.Set.of("BREAD", "PORK", "DRY")));
        meals.add(makeDish("Bánh Cuốn (Chả quế)", "Bữa sáng", 400.0, 12.0, 60.0, 10.0, 1.5, MealCategory.HIGH_CARB, MealType.BREAKFAST, "đĩa", java.util.Set.of("RICE", "PORK", "DRY")));
        meals.add(makeDish("Xôi Xéo", "Nếp và đậu xanh", 550.0, 10.0, 80.0, 20.0, 3.0, MealCategory.HIGH_CARB, MealType.BREAKFAST, "gói", java.util.Set.of("RICE", "DRY")));
        meals.add(makeDish("Cháo Lòng", "Nhiều đạm", 400.0, 25.0, 40.0, 15.0, 1.0, MealCategory.BALANCED, MealType.BREAKFAST, "bát", java.util.Set.of("RICE", "PORK", "SOUP")));
        meals.add(makeDish("Yến Mạch Sữa Chua", "Healthy breakfast", 350.0, 12.0, 55.0, 8.0, 8.0, MealCategory.BALANCED, MealType.BREAKFAST, "bát", java.util.Set.of("OATS", "DRY")));
        
        // BỮA CHÍNH (MAIN_DISH - Trưa/Tối)
        meals.add(makeDish("Cơm Rang Dưa Bò", "Nhiều calo", 650.0, 25.0, 85.0, 22.0, 2.5, MealCategory.HIGH_CARB, MealType.MAIN_DISH, "đĩa", java.util.Set.of("RICE", "BEEF", "DRY")));
        meals.add(makeDish("Cơm Tấm Sườn Bì", "Sài Gòn đặc biệt", 600.0, 30.0, 70.0, 20.0, 2.0, MealCategory.HIGH_CARB, MealType.MAIN_DISH, "đĩa", java.util.Set.of("RICE", "PORK", "DRY")));
        meals.add(makeDish("Bún Chả (Suất thường)", "Chấm nước mắm", 550.0, 25.0, 65.0, 20.0, 2.0, MealCategory.HIGH_CARB, MealType.MAIN_DISH, "suất", java.util.Set.of("NOODLE", "PORK", "DRY")));
        meals.add(makeDish("Cơm Gà Luộc", "Đơn giản healthy", 500.0, 35.0, 60.0, 10.0, 1.5, MealCategory.BALANCED, MealType.MAIN_DISH, "đĩa", java.util.Set.of("RICE", "CHICKEN", "DRY")));
        meals.add(makeDish("Salad Ức Gà Sốt Mè", "Healthy", 300.0, 35.0, 10.0, 12.0, 5.0, MealCategory.LOW_CARB, MealType.MAIN_DISH, "đĩa", java.util.Set.of("CHICKEN", "SALAD")));
        meals.add(makeDish("Bít Tết Bò", "Steak", 450.0, 40.0, 5.0, 28.0, 1.0, MealCategory.LOW_CARB, MealType.MAIN_DISH, "đĩa", java.util.Set.of("BEEF", "DRY")));
        meals.add(makeDish("Cá Hồi Áp Chảo", "Omega-3", 400.0, 35.0, 3.0, 26.0, 0.5, MealCategory.LOW_CARB, MealType.MAIN_DISH, "đĩa", java.util.Set.of("FISH", "DRY")));
        meals.add(makeDish("Miến Gà", "Nhẹ bụng", 350.0, 25.0, 45.0, 8.0, 1.5, MealCategory.BALANCED, MealType.MAIN_DISH, "bát", java.util.Set.of("NOODLE", "CHICKEN", "SOUP")));
        
        // BỮA PHỤ (SNACK)
        meals.add(makeDish("Chuối", "Năng lượng nhanh", 89.0, 1.1, 22.8, 0.3, 2.6, MealCategory.HIGH_CARB, MealType.SNACK, "quả", java.util.Set.of("FRUIT")));
        meals.add(makeDish("Táo", "Giàu xơ", 52.0, 0.3, 13.8, 0.2, 2.4, MealCategory.BALANCED, MealType.SNACK, "quả", java.util.Set.of("FRUIT")));
        meals.add(makeDish("Cam", "Vitamin C", 47.0, 0.9, 11.8, 0.1, 2.4, MealCategory.BALANCED, MealType.SNACK, "quả", java.util.Set.of("FRUIT")));
        meals.add(makeDish("Whey Protein Shake", "Bổ sung đạm", 120.0, 24.0, 3.0, 1.0, 0.0, MealCategory.LOW_CARB, MealType.SNACK, "ly", java.util.Set.of("PROTEIN")));
        meals.add(makeDish("Hạnh Nhân (30g)", "Hạt dinh dưỡng", 170.0, 6.0, 6.0, 15.0, 3.5, MealCategory.BALANCED, MealType.SNACK, "nắm", java.util.Set.of("NUTS")));
        meals.add(makeDish("Sữa Chua Hy Lạp", "Protein cao", 100.0, 10.0, 6.0, 4.0, 0.0, MealCategory.BALANCED, MealType.SNACK, "hộp", java.util.Set.of("DAIRY", "PROTEIN")));
        
        // MÓN ĂN KÈM (SIDE_DISH)
        meals.add(makeDish("Gỏi Cuốn (3 cái)", "Tôm thịt", 250.0, 15.0, 35.0, 5.0, 3.0, MealCategory.BALANCED, MealType.SIDE_DISH, "suất", java.util.Set.of("RICE", "SHRIMP", "PORK")));
        meals.add(makeDish("Canh Rau Củ", "Thanh mát", 80.0, 3.0, 12.0, 2.0, 4.0, MealCategory.BALANCED, MealType.SIDE_DISH, "bát", java.util.Set.of("SOUP", "VEGETABLE")));
        
        mealRepository.saveAll(meals);
        return "Database seeded with " + meals.size() + " items!";
    }
    
    // Helper tạo Nguyên liệu (100g)
    private Meal makeIngredient(String name, String desc, Double cal, Double p, Double c, Double f, Double fiber, MealCategory cat) {
        Meal m = new Meal();
        m.setName(name);
        m.setDescription(desc);
        m.setCalories(cal);
        m.setProtein(p);
        m.setCarbs(c);
        m.setFat(f);
        m.setFiber(fiber);
        m.setCategory(cat);
        m.setIsIngredient(true);
        m.setUnit("gram");
        m.setType(null); // Ingredients không có type
        return m;
    }
    
    // Helper tạo Món ăn (Suất)
    private Meal makeDish(String name, String desc, Double cal, Double p, Double c, Double f, Double fiber, MealCategory cat, MealType type, String unit, java.util.Set<String> tags) {
        Meal m = new Meal();
        m.setName(name);
        m.setDescription(desc);
        m.setCalories(cal);
        m.setProtein(p);
        m.setCarbs(c);
        m.setFat(f);
        m.setFiber(fiber);
        m.setCategory(cat);
        m.setType(type);
        m.setIsIngredient(false);
        m.setUnit(unit);
        m.setTags(tags != null ? tags : new java.util.HashSet<>());
        return m;
    }
}
