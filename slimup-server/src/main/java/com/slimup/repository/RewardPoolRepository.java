package com.slimup.repository;

import com.slimup.entity.RewardPool;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RewardPoolRepository extends JpaRepository<RewardPool, Long> {

    default RewardPool getPool() {
        return findById(1L).orElseGet(() -> {
            RewardPool pool = new RewardPool();
            pool.setId(1L);
            return save(pool);
        });
    }
}
