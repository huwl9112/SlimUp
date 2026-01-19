package com.slimup.repository;

import com.slimup.entity.Reward;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RewardRepository extends JpaRepository<Reward, Long> {

    List<Reward> findByUserId(Long userId);

    Page<Reward> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<Reward> findByStatus(String status);
}
