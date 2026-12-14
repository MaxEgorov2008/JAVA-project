package com.example.monitoring.repository;

import com.example.monitoring.entity.HealthCheckEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface HealthCheckRepository extends JpaRepository<HealthCheckEntity, Long> {
    List<HealthCheckEntity> findByAppIdAndCheckedAtBetweenOrderByCheckedAtAsc(
            Long appId, LocalDateTime from, LocalDateTime to);
}
