package com.slimup.repository;

import com.slimup.entity.Deposit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepositRepository extends JpaRepository<Deposit, Long> {

    Optional<Deposit> findByPlanId(Long planId);

    Optional<Deposit> findByTransactionId(String transactionId);

    List<Deposit> findByUserId(Long userId);

    List<Deposit> findByStatus(String status);
}
