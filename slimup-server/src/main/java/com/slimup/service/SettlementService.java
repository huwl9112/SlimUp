package com.slimup.service;

import com.slimup.common.exception.BusinessException;
import com.slimup.entity.Deposit;
import com.slimup.entity.RewardPool;
import com.slimup.entity.TrackingPlan;
import com.slimup.entity.User;
import com.slimup.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SettlementService {

    private final TrackingPlanRepository planRepository;
    private final DepositRepository depositRepository;
    private final CheckInRepository checkInRepository;
    private final RewardPoolRepository rewardPoolRepository;
    private final UserRepository userRepository;
    private final PaymentService paymentService;

    @Value("${app.goal-achievement-rate:0.80}")
    private double goalAchievementRate;

    /**
     * Process settlement for plans ending today
     */
    @Transactional
    public void processSettlements() {
        LocalDate today = LocalDate.now();
        List<TrackingPlan> plans = planRepository.findByEndDateAndStatus(today, TrackingPlan.STATUS_ACTIVE);

        for (TrackingPlan plan : plans) {
            try {
                settlePlan(plan);
            } catch (Exception e) {
                log.error("Settlement failed for plan: {}", plan.getId(), e);
            }
        }
    }

    @Transactional
    public void settlePlan(TrackingPlan plan) {
        if (plan.getFinalWeight() == null) {
            // Move to pending verify status
            plan.setStatus(TrackingPlan.STATUS_PENDING_VERIFY);
            planRepository.save(plan);
            log.info("Plan moved to pending verify: {}", plan.getId());
            return;
        }

        double achievementRate = plan.getAchievementRate();
        boolean achieved = achievementRate >= goalAchievementRate;

        if (achieved) {
            plan.setStatus(TrackingPlan.STATUS_COMPLETED_SUCCESS);
            
            // Refund deposit if paid mode
            if (plan.isPaid()) {
                Deposit deposit = depositRepository.findByPlanId(plan.getId()).orElse(null);
                if (deposit != null && deposit.isFrozen()) {
                    paymentService.refundDeposit(deposit.getId());
                }
            }
        } else {
            plan.setStatus(TrackingPlan.STATUS_COMPLETED_FAILED);
            
            // Forfeit deposit if paid mode
            if (plan.isPaid()) {
                Deposit deposit = depositRepository.findByPlanId(plan.getId()).orElse(null);
                if (deposit != null && deposit.isFrozen()) {
                    forfeitToPool(deposit);
                }
            }
        }

        // Update user's current weight
        User user = userRepository.findById(plan.getUserId()).orElse(null);
        if (user != null && plan.getFinalWeight() != null) {
            user.setCurrentWeight(plan.getFinalWeight());
            userRepository.save(user);
        }

        planRepository.save(plan);
        log.info("Plan settled: id={}, status={}, rate={}", 
                plan.getId(), plan.getStatus(), achievementRate);
    }

    @Transactional
    public void forfeitToPool(Deposit deposit) {
        deposit.setStatus(Deposit.STATUS_FORFEITED);
        depositRepository.save(deposit);

        RewardPool pool = rewardPoolRepository.getPool();
        pool.addFunds(deposit.getAmount());
        rewardPoolRepository.save(pool);

        log.info("Deposit forfeited to pool: depositId={}, amount={}", 
                deposit.getId(), deposit.getAmount());
    }

    @Transactional
    public void verifyFinalWeight(Long userId, Long planId, BigDecimal weight) {
        TrackingPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new BusinessException("PLAN_NOT_FOUND", "计划不存在"));

        if (!plan.getUserId().equals(userId)) {
            throw new BusinessException("FORBIDDEN", "无权操作");
        }

        plan.setFinalWeight(weight);
        planRepository.save(plan);

        log.info("Final weight verified: planId={}, weight={}", planId, weight);

        // Trigger settlement if end date has passed
        if (!LocalDate.now().isBefore(plan.getEndDate())) {
            settlePlan(plan);
        }
    }

    public Map<String, Object> getSettlementDetail(Long userId, Long planId) {
        TrackingPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new BusinessException("PLAN_NOT_FOUND", "计划不存在"));

        if (!plan.getUserId().equals(userId)) {
            throw new BusinessException("FORBIDDEN", "无权访问");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("plan_id", plan.getId());
        result.put("start_weight", plan.getStartWeight());
        result.put("end_weight", plan.getFinalWeight());
        result.put("target_loss", plan.getTargetLoss());
        result.put("actual_loss", plan.getActualLoss());
        result.put("achievement_rate", (int)(plan.getAchievementRate() * 100));
        
        String status = "pending";
        if (TrackingPlan.STATUS_COMPLETED_SUCCESS.equals(plan.getStatus())) {
            status = "goal_achieved";
        } else if (TrackingPlan.STATUS_COMPLETED_FAILED.equals(plan.getStatus())) {
            status = "goal_not_achieved";
        }
        result.put("status", status);

        Deposit deposit = depositRepository.findByPlanId(planId).orElse(null);
        if (deposit != null) {
            result.put("deposit_status", deposit.getStatus());
            result.put("deposit_amount", deposit.getAmount());
        }

        return result;
    }
}
