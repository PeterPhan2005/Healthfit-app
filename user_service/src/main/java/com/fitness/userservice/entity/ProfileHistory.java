package com.fitness.userservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "profile_history")
@Data
@NoArgsConstructor
public class ProfileHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    private String userId;
    private LocalDate date;
    
    // 3 chỉ số chính để vẽ biểu đồ
    private Double weightKg;
    private Double tdee;
    private Double bmi;
}
