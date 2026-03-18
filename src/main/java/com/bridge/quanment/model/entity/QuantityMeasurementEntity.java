package com.bridge.quanment.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * JPA entity representing a single quantity measurement record stored in the
 * {@code quantity_measurements} table. Indexes on {@code operation} and
 * {@code measurement_type} support common query filters without full-table scans.
 */
@Entity
@Table(name = "quantity_measurements", indexes = {
        @Index(name = "idx_operation", columnList = "operation"),
        @Index(name = "idx_measurement_type", columnList = "measurement_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuantityMeasurementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String operation;

    @Column(name = "measurement_type", nullable = false)
    private String measurementType;

    // Stored under the column alias "measurement_value" to avoid conflicts with reserved words in some databases.
    @Column(name = "measurement_value", nullable = false)
    private Double value;

    @Column(nullable = false)
    private String unit;

    // createdAt is set once at insert time; updatable = false prevents accidental overwrites on update.
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Initialises both timestamp fields before the entity is first persisted.
     * JPA calls this automatically via the {@code @PrePersist} lifecycle hook.
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Refreshes {@code updatedAt} whenever the entity is modified.
     * JPA calls this automatically via the {@code @PreUpdate} lifecycle hook.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
