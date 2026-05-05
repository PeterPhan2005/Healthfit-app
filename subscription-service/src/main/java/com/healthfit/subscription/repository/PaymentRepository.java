package com.healthfit.subscription.repository;

import com.healthfit.subscription.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Find payment by transaction reference
     */
    Optional<Payment> findByVnpTxnRef(String vnpTxnRef);

    /**
     * Find all payments for a user
     */
    List<Payment> findByUserIdOrderByCreatedAtDesc(String userId);

    /**
     * Find successful payments for a user
     */
    List<Payment> findByUserIdAndStatusOrderByCreatedAtDesc(String userId, Payment.PaymentStatus status);
}

