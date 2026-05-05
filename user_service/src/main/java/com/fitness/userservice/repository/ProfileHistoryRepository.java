package com.fitness.userservice.repository;

import com.fitness.userservice.entity.ProfileHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProfileHistoryRepository extends JpaRepository<ProfileHistory, UUID> {
    List<ProfileHistory> findByUserIdAndDateBetween(String userId, LocalDate startDate, LocalDate endDate);
    Optional<ProfileHistory> findByUserIdAndDate(String userId, LocalDate date);
}
