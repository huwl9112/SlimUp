package com.slimup.entity;

import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "reward_pool")
public class RewardPool {

    @Id
    @Column(name = "id")
    private Long id = 1L;

    @Column(name = "balance", nullable = false, precision = 12, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "total_in", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalIn = BigDecimal.ZERO;

    @Column(name = "total_out", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalOut = BigDecimal.ZERO;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public void addFunds(BigDecimal amount) {
        this.balance = this.balance.add(amount);
        this.totalIn = this.totalIn.add(amount);
        this.updatedAt = LocalDateTime.now();
    }

    public void deductFunds(BigDecimal amount) {
        this.balance = this.balance.subtract(amount);
        this.totalOut = this.totalOut.add(amount);
        this.updatedAt = LocalDateTime.now();
    }
}
