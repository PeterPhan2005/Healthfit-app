package com.healthfit.subscription.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Payment Entity - Track subscription payments
 */
@Entity
@Table(name = "payments", indexes = {
    @Index(name = "idx_payment_user", columnList = "userId"),
    @Index(name = "idx_payment_txn", columnList = "vnpTxnRef")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 36)
    private String userId;

    @Column(nullable = false)
    private String vnpTxnRef; // Transaction reference

    @Column(nullable = false)
    private Long amount; // Amount in VND (smallest unit)

    @Column(nullable = false)
    private String orderInfo;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.PENDING;

    @Column
    private String vnpTransactionNo; // VNPay transaction number

    @Column
    private String vnpResponseCode;

    @Column
    private String vnpBankCode;

    @Column(length = 1000)
    private String vnpSecureHash;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime paidAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum PaymentStatus {
        PENDING,    // Waiting for payment
        SUCCESS,    // Payment successful
        FAILED,     // Payment failed
        CANCELLED   // Payment cancelled
    }
}

