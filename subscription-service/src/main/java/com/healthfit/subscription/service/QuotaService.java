package com.healthfit.subscription.service;

import com.healthfit.subscription.entity.UserSubscription;
import com.healthfit.subscription.entity.UsageQuota;
import com.healthfit.subscription.repository.UsageQuotaRepository;
import com.healthfit.subscription.repository.UserSubscriptionRepository;
import com.healthfit.common.exception.ForbiddenException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class QuotaService {

    private final UsageQuotaRepository quotaRepository;
    private final UserSubscriptionRepository userSubscriptionRepository;

    // Only chat quota is enforced
    private static final int FREE_CHAT_LIMIT_PER_DAY = 25; // Chat limit for FREE users (PRO = unlimited)

    @Transactional
    public UsageQuota getOrCreateQuota(String userId) {
        String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        return quotaRepository.findByUserIdAndMonth(userId, currentMonth)
                .orElseGet(() -> quotaRepository.save(UsageQuota.builder()
                        .userId(userId)
                        .month(currentMonth)
                        .metricsCount(0)
                        .workoutsCount(0)
                        .mealsCount(0)
                        .calculationsToday(0)
                        .build()));
    }

    public boolean isUserPro(String userId) {
        return userSubscriptionRepository.findByUserId(userId)
                .map(UserSubscription::isProActive)
                .orElse(false);
    }

    /**
     * @deprecated Metrics quota is no longer enforced. All users have unlimited metrics.
     * This method is kept for backward compatibility but does nothing.
     */
    @Deprecated
    @Transactional
    public void checkAndIncrementMetrics(String userId) {
        log.debug("Metrics quota check skipped - metrics are unlimited for all users");
    }

    /**
     * @deprecated Workouts quota is no longer enforced. All users have unlimited workouts.
     * This method is kept for backward compatibility but does nothing.
     */
    @Deprecated
    @Transactional
    public void checkAndIncrementWorkouts(String userId) {
        log.debug("Workouts quota check skipped - workouts are unlimited for all users");
    }

    /**
     * @deprecated Meals quota is no longer enforced. All users have unlimited meals.
     * This method is kept for backward compatibility but does nothing.
     */
    @Deprecated
    @Transactional
    public void checkAndIncrementMeals(String userId) {
        log.debug("Meals quota check skipped - meals are unlimited for all users");
    }

    /**
     * @deprecated Calculations (BMI, BMR, TDEE) are now unlimited for all users.
     * This method is kept for backward compatibility but does nothing.
     */
    @Deprecated
    @Transactional
    public void checkAndIncrementCalculations(String userId) {
        log.debug("Calculation quota check skipped - calculations are unlimited for all users");
    }

    /**
     * Check and increment chat message quota for FREE users.
     * PRO users have unlimited chat messages.
     * FREE users are limited to 25 chat messages per day.
     */
    @Transactional
    public void checkAndIncrementChatMessages(String userId) {
        if (isUserPro(userId)) {
            log.debug("PRO user {} - unlimited chat messages", userId);
            return; // PRO users have unlimited chat
        }
        
        UsageQuota quota = getOrCreateQuota(userId);
        quota.resetChatIfNewDay();
        
        if (quota.getChatMessagesToday() >= FREE_CHAT_LIMIT_PER_DAY) {
            throw new ForbiddenException(
                String.format("FREE tier limit: %d/%d chat messages today. Upgrade to PRO for unlimited chat!",
                    quota.getChatMessagesToday(), FREE_CHAT_LIMIT_PER_DAY));
        }
        
        quota.setChatMessagesToday(quota.getChatMessagesToday() + 1);
        quota.setLastChatDate(LocalDate.now());
        quotaRepository.save(quota);
        
        log.info("Chat quota incremented for user {}: {}/{}", 
            userId, quota.getChatMessagesToday(), FREE_CHAT_LIMIT_PER_DAY);
    }

    @Transactional
    public QuotaStatus getQuotaStatus(String userId) {
        boolean isPro = isUserPro(userId);
        UsageQuota quota = getOrCreateQuota(userId);
        quota.resetChatIfNewDay(); // Reset chat quota if new day
        
        return QuotaStatus.builder()
                .isPremium(isPro)
                // Chat quota fields (only active quota)
                .chatMessagesUsedToday(quota.getChatMessagesToday())
                .chatMessagesLimitToday(isPro ? -1 : FREE_CHAT_LIMIT_PER_DAY)
                .month(quota.getMonth())
                .build();
    }

    @lombok.Data
    @lombok.Builder
    public static class QuotaStatus {
        private Boolean isPremium;
        
        // Chat quota fields (only active quota)
        private Integer chatMessagesUsedToday;
        private Integer chatMessagesLimitToday; // 25 for FREE, -1 for PRO (unlimited)
        
        private String month;
    }
}
