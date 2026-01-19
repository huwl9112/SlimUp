package com.slimup.service;

import com.slimup.common.exception.BusinessException;
import com.slimup.dto.request.CreatePlanRequest;
import com.slimup.dto.response.TrackingPlanResponse;
import com.slimup.entity.TrackingPlan;
import com.slimup.entity.User;
import com.slimup.repository.CheckInRepository;
import com.slimup.repository.TrackingPlanRepository;
import com.slimup.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlanService {

    private final TrackingPlanRepository planRepository;
    private final CheckInRepository checkInRepository;
    private final UserRepository userRepository;

    @Value("${app.plan-duration-days:30}")
    private int planDurationDays;

    public TrackingPlanResponse getCurrentPlan(Long userId) {
        TrackingPlan plan = planRepository.findActiveByUserId(userId)
                .orElse(null);

        if (plan == null) {
            return null;
        }

        int checkedDays = checkInRepository.countByPlanId(plan.getId());
        // TODO: Get deposit info if paid mode
        return TrackingPlanResponse.fromEntity(plan, checkedDays, null);
    }

    public TrackingPlan getPlanById(Long planId) {
        return planRepository.findById(planId)
                .orElseThrow(() -> new BusinessException("PLAN_NOT_FOUND", "计划不存在"));
    }

    @Transactional
    public TrackingPlanResponse createPlan(Long userId, CreatePlanRequest request) {
        // Check if user has active plan
        planRepository.findActiveByUserId(userId).ifPresent(p -> {
            throw new BusinessException("PLAN_EXISTS", "您已有进行中的计划");
        });

        // Get user info
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));

        if (!user.isProfileCompleted()) {
            throw new BusinessException("PROFILE_INCOMPLETE", "请先完善个人资料");
        }

        // Create plan
        TrackingPlan plan = new TrackingPlan();
        plan.setUserId(userId);
        plan.setMode(request.getMode());
        plan.setStartDate(LocalDate.now());
        plan.setEndDate(LocalDate.now().plusDays(planDurationDays));
        plan.setStartWeight(user.getCurrentWeight());
        plan.setTargetWeight(user.getCurrentWeight().subtract(user.getTargetLoss()));
        plan.setStatus(TrackingPlan.STATUS_ACTIVE);
        plan.setReminderTime(LocalTime.parse(request.getReminderTime()));

        plan = planRepository.save(plan);
        log.info("Plan created: userId={}, planId={}, mode={}", userId, plan.getId(), plan.getMode());

        return TrackingPlanResponse.fromEntity(plan, 0, null);
    }

    @Transactional
    public TrackingPlanResponse upgradeToPaid(Long userId, Long planId) {
        TrackingPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new BusinessException("PLAN_NOT_FOUND", "计划不存在"));

        if (!plan.getUserId().equals(userId)) {
            throw new BusinessException("FORBIDDEN", "无权操作");
        }

        if (!plan.isActive()) {
            throw new BusinessException("PLAN_NOT_ACTIVE", "计划已结束");
        }

        if (plan.isPaid()) {
            throw new BusinessException("ALREADY_PAID", "已是付费模式");
        }

        // Mark as pending payment (actual upgrade happens after payment callback)
        // Return payment URL
        return TrackingPlanResponse.fromEntity(plan, 0, null);
    }

    @Transactional
    public void updatePlanStatus(Long planId, String status) {
        TrackingPlan plan = getPlanById(planId);
        plan.setStatus(status);
        planRepository.save(plan);
        log.info("Plan status updated: planId={}, status={}", planId, status);
    }
}
