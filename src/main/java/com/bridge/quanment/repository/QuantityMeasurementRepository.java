package com.bridge.quanment.repository;

import com.bridge.quanment.model.entity.QuantityMeasurementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data JPA repository for {@link QuantityMeasurementEntity}.
 * Standard CRUD methods are inherited from {@link JpaRepository}; the
 * additional methods below provide domain-specific query access.
 */
@Repository
public interface QuantityMeasurementRepository extends JpaRepository<QuantityMeasurementEntity, Long> {

    /** Returns all measurements that match the given operation (e.g. "ADD"). */
    List<QuantityMeasurementEntity> findByOperation(String operation);

    /** Returns all measurements for the given measurement category (e.g. "LENGTH"). */
    List<QuantityMeasurementEntity> findByMeasurementType(String measurementType);

    /** Returns measurements created after the supplied date, useful for recent-activity queries. */
    List<QuantityMeasurementEntity> findByCreatedAtAfter(LocalDateTime date);

    /**
     * JPQL alternative to {@link #findByMeasurementType} — named {@code findSuccessfulByType}
     * to distinguish it semantically, though the underlying filter is the same.
     * Kept as JPQL to allow future WHERE-clause expansion without a method-name refactor.
     */
    @Query("SELECT q FROM QuantityMeasurementEntity q WHERE q.measurementType = :type")
    List<QuantityMeasurementEntity> findSuccessfulByType(@Param("type") String type);
}
