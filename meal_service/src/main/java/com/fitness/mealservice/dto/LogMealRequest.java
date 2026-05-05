package com.fitness.mealservice.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class LogMealRequest {
    private UUID mealId;
    private Double quantity;
}
