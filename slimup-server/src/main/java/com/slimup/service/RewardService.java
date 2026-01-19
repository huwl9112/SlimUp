package com.slimup.service;

import com.slimup.entity.Reward;
import com.slimup.entity.RewardPool;
import com.slimup.entity.TrackingPlan;
import com.slimup.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RewardService {

    private final RewardRepository rewardRepository;
    private final RewardPoolRepository rewardPoolRepository;
    private final TrackingPlanRepository planRepository;
    private final CheckInRepository checkInRepository;

    @Value("${app.excellent-achievement-rate:1.20}")
    private double excellentAchievementRate;

    public Map<String, Object> getPoolInfo() {
        RewardPool pool = rewardPoolRepository.getPool();

        Map<String, Object> result = new HashMap<>();
        result.put("balance", pool.getBalance());
        
        // Next distribution date is 1st of next month
        LocalDate nextMonth = LocalDate.now().plusMonths(1).withDayOfMonth(1);
        result.put("next_distribution_date", nextMonth.toString());
        result.put("distribution_rules", 
            "达标用户中，连续打卡30天且超额完成目标的用户可参与分配");

        return result;
    }

    public Map<String, Object> getUserRewards(Long userId, int page, int size) {
        Page<Reward> rewards = rewardRepository.findByUserIdOrderByCreatedAtDesc(
            userId, PageRequest.of(page - 1, size));

        Map<String, Object> result = new HashMap<>();
        result.put("total", rewards.getTotalElements());
        result.put("items", rewards.getContent().stream()
            .map(r -> Map.of(
                "id", r.getId(),
                "amount", r.getAmount(),
                "reason", r.getReason(),
                "status", r.getStatus(),
                "created_at", r.getCreatedAt(),
                "paid_at", r.getPaidAt()
            ))
            .collect(Collectors.toList()));

        return result;
    }

    /**
     * Distribute rewards to excellent users
     * Called on the 1st of each month
     */
    @Transactional
    public void distributeRewards() {
        RewardPool pool = rewardPoolRepository.getPool();
        
        if (pool.getBalance().compareTo(BigDecimal.ZERO) <= 0) {
            log.info("Reward pool is empty, skipping distribution");
            return;
        }

        // Find excellent users from last month
        LocalDate lastMonth = LocalDate.now().minusMonths(1);
        LocalDate startDate = lastMonth.withDayOfMonth(1);
        LocalDate endDate = lastMonth.withDayOfMonth(lastMonth.lengthOfMonth());

        List<TrackingPlan> completedPlans = planRepository.findByEndDateAndStatus(
            endDate, TrackingPlan.STATUS_COMPLETED_SUCCESS);

        List<TrackingPlan> excellentPlans = completedPlans.stream()
            .filter(plan -> {
                // Check achievement rate >= 120%
                if (plan.getAchievementRate() < excellentAchievementRate) {
                    return false;
                }
                // Check 30 consecutive days check-in
                int checkedDays = checkInRepository.countByPlanIdAndDateRange(
                    plan.getId(), startDate, endDate);
                return checkedDays >= 30;
            })
            .collect(Collectors.toList());

        if (excellentPlans.isEmpty()) {
            log.info("No excellent users found, skipping distribution");
            return;
        }

        // Distribute 50% of pool balance
        BigDecimal totalDistribution = pool.getBalance()
            .multiply(new BigDecimal("0.5"))
            .setScale(2, RoundingMode.DOWN);

        BigDecimal perUserAmount = totalDistribution
            .divide(new BigDecimal(excellentPlans.size()), 2, RoundingMode.DOWN);

        for (TrackingPlan plan : excellentPlans) {
            Reward reward = new Reward();
            reward.setUserId(plan.getUserId());
            reward.setPoolId(pool.getId());
            reward.setPlanId(plan.getId());
            reward.setAmount(perUserAmount);
            reward.setReason("优秀用户奖励 - " + lastMonth.getMonth().getValue() + "月");
            reward.setStatus(Reward.STATUS_PENDING);
            rewardRepository.save(reward);
        }

        pool.deductFunds(perUserAmount.multiply(new BigDecimal(excellentPlans.size())));
        rewardPoolRepository.save(pool);

        log.info("Rewards distributed: {} users, {} each", 
                excellentPlans.size(), perUserAmount);
    }
}
