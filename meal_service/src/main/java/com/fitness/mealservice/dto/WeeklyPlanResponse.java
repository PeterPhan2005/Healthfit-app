package com.fitness.mealservice.dto;

import lombok.Data;
import java.util.List;

@Data
public class WeeklyPlanResponse {
    private String fromDate;
    private String toDate;
    private List<DailyMealPlanResponse> days; // List 7 ngày
}
