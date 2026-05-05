package com.fitness.authservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "accounts")
@Data
@NoArgsConstructor
public class Account {
    @Id
    private String accountId; // Lưu UUID dạng String
    
    @Column(unique = true, nullable = false)
    private String email;
    
    private String passwordHash;
    
    private String role; // "USER", "ADMIN"
}
