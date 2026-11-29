package com.kluniversity.cloud09.repository;

import com.kluniversity.cloud09.entity.NegativeTestRunEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NegativeTestRunRepository extends JpaRepository<NegativeTestRunEntity, Long> {
    List<NegativeTestRunEntity> findByTestIdOrderByTimestampDesc(String testId);
    List<NegativeTestRunEntity> findAllByOrderByTimestampDesc();
}
