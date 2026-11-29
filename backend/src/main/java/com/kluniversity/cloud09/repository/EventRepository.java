package com.kluniversity.cloud09.repository;

import com.kluniversity.cloud09.entity.EventEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<EventEntity, Long> {

    Optional<EventEntity> findByEventId(String eventId);

    Optional<EventEntity> findByCorrelationId(String correlationId);

    boolean existsByCorrelationId(String correlationId);

    List<EventEntity> findByPipelineType(String pipelineType);

    long countByPipelineType(String pipelineType);

    long countByStatus(String status);

    long countByPipelineTypeAndStatus(String pipelineType, String status);

    Page<EventEntity> findByPipelineTypeOrderByCreatedAtDesc(String pipelineType, Pageable pageable);

    @Query("SELECT AVG(e.processingTimeMs) FROM EventEntity e WHERE e.status = 'PROCESSED' AND e.pipelineType = :pipelineType")
    Double findAvgProcessingTimeMsByPipelineType(@Param("pipelineType") String pipelineType);

    @Query("SELECT AVG(e.processingTimeMs) FROM EventEntity e WHERE e.status = 'PROCESSED'")
    Double findAvgProcessingTimeMs();

    @Query("SELECT e.processingTimeMs FROM EventEntity e WHERE e.status = 'PROCESSED' AND e.pipelineType = :pipelineType ORDER BY e.processingTimeMs ASC")
    List<Long> findAllProcessingTimesMsSortedByPipelineType(@Param("pipelineType") String pipelineType);

    @Query("SELECT e.processingTimeMs FROM EventEntity e WHERE e.status = 'PROCESSED' ORDER BY e.processingTimeMs ASC")
    List<Long> findAllProcessingTimesMsSorted();
}
