package com.slimup.dto.response;

import com.slimup.entity.TrackingPlan;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
public class TrackingPlanResponse {
    private Long id;
    private String mode;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal startWeight;
    private BigDecimal targetWeight;
    private BigDecimal finalWeight;
    private String status;
    private LocalTime reminderTime;
    private int daysRemaining;
    private int checkedDays;
    private int totalDays;
    private DepositInfo deposit;

    @Data
    @Builder
    public static class DepositInfo {
        private BigDecimal amount;
        private String status;
    }

    public static TrackingPlanResponse fromEntity(TrackingPlan plan, int checkedDays, DepositInfo deposit) {
        return TrackingPlanResponse.builder()
                .id(plan.getId())
                .mode(plan.getMode())
                .startDate(plan.getStartDate())
                .endDate(plan.getEndDate())
                .startWeight(plan.getStartWeight())
                .targetWeight(plan.getTargetWeight())
                .finalWeight(plan.getFinalWeight())
                .status(plan.getStatus())
                .reminderTime(plan.getReminderTime())
                .daysRemaining(plan.getDaysRemaining())
                .checkedDays(checkedDays)
                .totalDays(plan.getTotalDays())
                .deposit(deposit)
                .build();
    }
}
