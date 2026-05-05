package com.healthfit.subscription.repository;

import com.healthfit.subscription.entity.UsageQuota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsageQuotaRepository extends JpaRepository<UsageQuota, Long> {

    /**
     * Find quota by user and month
     */
    Optional<UsageQuota> findByUserIdAndMonth(String userId, String month);

    /**
     * Delete old quotas (cleanup)
     */
    void deleteByMonth(String month);
}

