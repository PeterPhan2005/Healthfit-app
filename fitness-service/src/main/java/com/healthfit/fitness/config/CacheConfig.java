package com.healthfit.fitness.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Cache configuration for the fitness service.
 * Uses Caffeine as the cache provider with different TTL for different cache types.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * Configure Caffeine cache manager with multiple caches.
     * Each cache has its own expiration policy based on data volatility.
     */
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                "exercises",           // Exercise database - rarely changes
                "filteredExercises",   // Filtered exercise results - moderate volatility
                "userPrograms",        // User workout programs - high volatility
                "exerciseVariations"   // Exercise variations - rarely changes
        );
        
        // Default cache configuration
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .recordStats());
        
        return cacheManager;
    }

    /**
     * Exercise database cache - indefinite (24 hours, effectively permanent for a day)
     * Only changes on deployment with new seed data
     */
    @Bean
    public Caffeine<Object, Object> exercisesCaffeineConfig() {
        return Caffeine.newBuilder()
                .maximumSize(1)
                .expireAfterWrite(24, TimeUnit.HOURS)
                .recordStats();
    }

    /**
     * Filtered exercises cache - 1 hour
     * Results of exercise filtering based on user criteria
     */
    @Bean
    public Caffeine<Object, Object> filteredExercisesCaffeineConfig() {
        return Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(1, TimeUnit.HOURS)
                .recordStats();
    }

    /**
     * User programs cache - 5 minutes
     * User workout programs change frequently as users complete workouts
     */
    @Bean
    public Caffeine<Object, Object> userProgramsCaffeineConfig() {
        return Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .recordStats();
    }

    /**
     * Exercise variations cache - 1 hour
     * Exercise variation relationships rarely change
     */
    @Bean
    public Caffeine<Object, Object> exerciseVariationsCaffeineConfig() {
        return Caffeine.newBuilder()
                .maximumSize(200)
                .expireAfterWrite(1, TimeUnit.HOURS)
                .recordStats();
    }
}
