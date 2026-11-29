package com.kluniversity.cloud09.repository;

import com.kluniversity.cloud09.entity.KpiMetricEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface KpiMetricRepository extends JpaRepository<KpiMetricEntity, Long> {
    Optional<KpiMetricEntity> findFirstByMetricNameOrderByRecordedAtDesc(String metricName);
}
