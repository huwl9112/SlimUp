package com.slimup.repository;

import com.slimup.entity.ReminderLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReminderLogRepository extends JpaRepository<ReminderLog, Long> {

    List<ReminderLog> findByUserIdAndReminderDate(Long userId, LocalDate reminderDate);

    @Query("SELECT COUNT(r) FROM ReminderLog r WHERE r.userId = :userId AND r.reminderDate = :date")
    int countByUserIdAndDate(Long userId, LocalDate date);

    List<ReminderLog> findByPlanIdOrderByCallTimeDesc(Long planId);
}
