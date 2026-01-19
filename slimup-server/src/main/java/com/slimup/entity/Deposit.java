package com.slimup.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "deposits")
public class Deposit extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "plan_id", unique = true)
    private Long planId;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount = new BigDecimal("100.00");

    @Column(name = "status", nullable = false, length = 20)
    private String status = STATUS_FROZEN;

    @Column(name = "payment_channel", nullable = false, length = 20)
    private String paymentChannel = "alipay";

    @Column(name = "transaction_id", nullable = false, length = 64)
    private String transactionId;

    @Column(name = "refund_id", length = 64)
    private String refundId;

    @Column(name = "settled_at")
    private LocalDateTime settledAt;

    // Status constants
    public static final String STATUS_FROZEN = "frozen";
    public static final String STATUS_REFUNDING = "refunding";
    public static final String STATUS_REFUNDED = "refunded";
    public static final String STATUS_FORFEITED = "forfeited";

    public boolean isFrozen() {
        return STATUS_FROZEN.equals(status);
    }

    public boolean isRefunded() {
        return STATUS_REFUNDED.equals(status);
    }

    public boolean isForfeited() {
        return STATUS_FORFEITED.equals(status);
    }
}
