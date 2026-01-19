package com.slimup.service;

import com.slimup.common.exception.BusinessException;
import com.slimup.entity.Deposit;
import com.slimup.entity.TrackingPlan;
import com.slimup.integration.payment.AlipayService;
import com.slimup.repository.DepositRepository;
import com.slimup.repository.TrackingPlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final DepositRepository depositRepository;
    private final TrackingPlanRepository planRepository;
    private final AlipayService alipayService;

    @Value("${app.deposit-amount:100.00}")
    private BigDecimal depositAmount;

    /**
     * Create payment for a plan
     */
    public String createPayment(Long userId, Long planId) {
        TrackingPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new BusinessException("PLAN_NOT_FOUND", "计划不存在"));

        if (!plan.getUserId().equals(userId)) {
            throw new BusinessException("FORBIDDEN", "无权操作");
        }

        // Generate order number
        String orderNo = "SU" + System.currentTimeMillis() + 
                         String.format("%04d", (int)(Math.random() * 10000));

        // Create payment order
        String paymentString = alipayService.createAppPayOrder(
            orderNo,
            depositAmount,
            "瘦了么-追踪保证金"
        );

        // Pre-create deposit record (status = pending)
        Deposit deposit = new Deposit();
        deposit.setUserId(userId);
        deposit.setPlanId(planId);
        deposit.setAmount(depositAmount);
        deposit.setStatus("pending");
        deposit.setTransactionId(orderNo);
        depositRepository.save(deposit);

        log.info("Payment created: userId={}, planId={}, orderNo={}", userId, planId, orderNo);

        return paymentString;
    }

    /**
     * Handle payment callback
     */
    @Transactional
    public void handlePaymentCallback(String transactionId, String status, BigDecimal amount) {
        Deposit deposit = depositRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new BusinessException("DEPOSIT_NOT_FOUND", "订单不存在"));

        if (!"pending".equals(deposit.getStatus())) {
            log.warn("Deposit already processed: {}", transactionId);
            return;
        }

        if ("success".equals(status)) {
            deposit.setStatus(Deposit.STATUS_FROZEN);
            depositRepository.save(deposit);

            // Update plan to paid mode
            TrackingPlan plan = planRepository.findById(deposit.getPlanId()).orElse(null);
            if (plan != null) {
                plan.setMode(TrackingPlan.MODE_PAID);
                planRepository.save(plan);
            }

            log.info("Payment success: {}", transactionId);
        } else {
            deposit.setStatus("failed");
            depositRepository.save(deposit);
            log.info("Payment failed: {}", transactionId);
        }
    }

    /**
     * Refund deposit
     */
    @Transactional
    public boolean refundDeposit(Long depositId) {
        Deposit deposit = depositRepository.findById(depositId)
                .orElseThrow(() -> new BusinessException("DEPOSIT_NOT_FOUND", "保证金记录不存在"));

        if (!deposit.isFrozen()) {
            throw new BusinessException("INVALID_STATUS", "保证金状态不正确");
        }

        String refundNo = "RF" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        
        boolean success = alipayService.refund(
            deposit.getTransactionId(),
            deposit.getAmount(),
            refundNo
        );

        if (success) {
            deposit.setStatus(Deposit.STATUS_REFUNDED);
            deposit.setRefundId(refundNo);
            deposit.setSettledAt(LocalDateTime.now());
            depositRepository.save(deposit);
            log.info("Deposit refunded: {}", depositId);
            return true;
        } else {
            log.error("Deposit refund failed: {}", depositId);
            return false;
        }
    }

    /**
     * Forfeit deposit (transfer to reward pool)
     */
    @Transactional
    public void forfeitDeposit(Long depositId) {
        Deposit deposit = depositRepository.findById(depositId)
                .orElseThrow(() -> new BusinessException("DEPOSIT_NOT_FOUND", "保证金记录不存在"));

        if (!deposit.isFrozen()) {
            throw new BusinessException("INVALID_STATUS", "保证金状态不正确");
        }

        deposit.setStatus(Deposit.STATUS_FORFEITED);
        deposit.setSettledAt(LocalDateTime.now());
        depositRepository.save(deposit);

        // TODO: Add to reward pool
        log.info("Deposit forfeited: {}", depositId);
    }

    public Deposit getDepositByPlanId(Long planId) {
        return depositRepository.findByPlanId(planId).orElse(null);
    }
}
