package com.slimup.repository;

import com.slimup.entity.CheckIn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CheckInRepository extends JpaRepository<CheckIn, Long> {

    Optional<CheckIn> findByPlanIdAndCheckDate(Long planId, LocalDate checkDate);

    Optional<CheckIn> findByUserIdAndCheckDate(Long userId, LocalDate checkDate);

    List<CheckIn> findByPlanIdOrderByCheckDateDesc(Long planId);

    @Query("SELECT c FROM CheckIn c WHERE c.planId = :planId AND c.checkDate BETWEEN :startDate AND :endDate ORDER BY c.checkDate")
    List<CheckIn> findByPlanIdAndDateRange(Long planId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT COUNT(c) FROM CheckIn c WHERE c.planId = :planId")
    int countByPlanId(Long planId);

    @Query("SELECT COUNT(c) FROM CheckIn c WHERE c.planId = :planId AND c.checkDate BETWEEN :startDate AND :endDate")
    int countByPlanIdAndDateRange(Long planId, LocalDate startDate, LocalDate endDate);

    boolean existsByPlanIdAndCheckDate(Long planId, LocalDate checkDate);
}
