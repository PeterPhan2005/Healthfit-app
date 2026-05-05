package com.fitness.mealservice.repository;

import com.fitness.mealservice.entity.Meal;
import com.fitness.mealservice.entity.Meal.MealCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MealRepository extends JpaRepository<Meal, UUID> {
    List<Meal> findByCategory(MealCategory category);
    
    // Lấy tất cả nguyên liệu để nạp vào Dropdown
    List<Meal> findByIsIngredientTrue();
    
    // Tìm kiếm (giữ lại để backup nếu list quá dài)
    List<Meal> findByNameContainingIgnoreCase(String name);
    
    // [NEW] Tìm món theo Loại (Sáng/Trưa) và Nhóm chất (High/Low Carb)
    List<Meal> findByTypeAndCategory(Meal.MealType type, Meal.MealCategory category);
    
    // Backup: Tìm món theo Loại thôi (nếu ko tìm thấy category phù hợp)
    List<Meal> findByType(Meal.MealType type);
    
    // [NEW] Random meal query - PostgreSQL specific
    @Query(value = "SELECT * FROM meals WHERE category = :cat AND type = :type ORDER BY RANDOM() LIMIT 1", nativeQuery = true)
    Optional<Meal> findRandomMeal(@Param("cat") String cat, @Param("type") String type);
    
    // [NEW] Random meal by type only
    @Query(value = "SELECT * FROM meals WHERE type = :type ORDER BY RANDOM() LIMIT 1", nativeQuery = true)
    Optional<Meal> findRandomMealByType(@Param("type") String type);
}
