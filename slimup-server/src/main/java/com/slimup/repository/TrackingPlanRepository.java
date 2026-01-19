package com.slimup.repository;

import com.slimup.entity.TrackingPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TrackingPlanRepository extends JpaRepository<TrackingPlan, Long> {

    Optional<TrackingPlan> findByUserIdAndStatus(Long userId, String status);

    @Query("SELECT p FROM TrackingPlan p WHERE p.userId = :userId AND p.status = 'active'")
    Optional<TrackingPlan> findActiveByUserId(Long userId);

    List<TrackingPlan> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<TrackingPlan> findByEndDateAndStatus(LocalDate endDate, String status);

    @Query("SELECT p FROM TrackingPlan p WHERE p.status = 'active' AND p.mode = 'paid' AND p.endDate <= :date")
    List<TrackingPlan> findPaidPlansEndingBefore(LocalDate date);

    @Query("SELECT p FROM TrackingPlan p WHERE p.status = 'active' AND p.mode = 'paid'")
    List<TrackingPlan> findAllActivePaidPlans();
}
