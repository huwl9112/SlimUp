package com.slimup.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "tracking_plans")
public class TrackingPlan extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "mode", nullable = false, length = 10)
    private String mode; // "free" or "paid"

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "start_weight", nullable = false, precision = 5, scale = 2)
    private BigDecimal startWeight;

    @Column(name = "target_weight", nullable = false, precision = 5, scale = 2)
    private BigDecimal targetWeight;

    @Column(name = "final_weight", precision = 5, scale = 2)
    private BigDecimal finalWeight;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "active";

    @Column(name = "reminder_time")
    private LocalTime reminderTime = LocalTime.of(21, 0);

    // Status constants
    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_PENDING_VERIFY = "pending_verify";
    public static final String STATUS_COMPLETED_SUCCESS = "completed_success";
    public static final String STATUS_COMPLETED_FAILED = "completed_failed";
    public static final String STATUS_CANCELLED = "cancelled";

    // Mode constants
    public static final String MODE_FREE = "free";
    public static final String MODE_PAID = "paid";

    public boolean isActive() {
        return STATUS_ACTIVE.equals(status);
    }

    public boolean isPaid() {
        return MODE_PAID.equals(mode);
    }

    public int getDaysRemaining() {
        LocalDate today = LocalDate.now();
        if (today.isAfter(endDate)) {
            return 0;
        }
        return (int) ChronoUnit.DAYS.between(today, endDate);
    }

    public int getTotalDays() {
        return (int) ChronoUnit.DAYS.between(startDate, endDate);
    }

    public BigDecimal getTargetLoss() {
        return startWeight.subtract(targetWeight);
    }

    public BigDecimal getActualLoss() {
        if (finalWeight == null) {
            return BigDecimal.ZERO;
        }
        return startWeight.subtract(finalWeight);
    }

    public double getAchievementRate() {
        BigDecimal targetLoss = getTargetLoss();
        if (targetLoss.doubleValue() <= 0) {
            return 0;
        }
        BigDecimal actualLoss = getActualLoss();
        return actualLoss.doubleValue() / targetLoss.doubleValue();
    }
}
