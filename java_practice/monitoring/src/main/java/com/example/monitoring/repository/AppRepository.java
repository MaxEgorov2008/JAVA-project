package com.example.monitoring.repository;

import com.example.monitoring.entity.AppEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AppRepository extends JpaRepository<AppEntity, Long> {
    List<AppEntity> findByActiveTrue();
}
