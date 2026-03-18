package com.bridge.quanment.service;

import com.bridge.quanment.exception.ResourceNotFoundException;
import com.bridge.quanment.model.dto.QuantityDTO;
import com.bridge.quanment.model.entity.QuantityMeasurementEntity;
import com.bridge.quanment.repository.QuantityMeasurementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service layer for quantity measurement operations. All public methods run
 * within a transaction; read-only methods are annotated accordingly so the
 * persistence provider can apply read optimisations (e.g. skip dirty-checking).
 */
@Service
@Transactional
public class QuantityMeasurementService {

    private final QuantityMeasurementRepository repository;

    // Constructor injection is preferred over field injection for testability.
    public QuantityMeasurementService(QuantityMeasurementRepository repository) {
        this.repository = repository;
    }

    public QuantityDTO createMeasurement(QuantityDTO dto) {
        QuantityMeasurementEntity entity = toEntity(dto);
        return toDto(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public QuantityDTO getMeasurementById(Long id) {
        return toDto(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<QuantityDTO> getAllMeasurements() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    public QuantityDTO updateMeasurement(Long id, QuantityDTO dto) {
        // Load the existing entity first so that @PreUpdate fires correctly and
        // unchanged fields (e.g. createdAt) are not accidentally overwritten.
        QuantityMeasurementEntity entity = findOrThrow(id);
        entity.setOperation(dto.getOperationType());
        entity.setMeasurementType(dto.getMeasurementType());
        entity.setValue(dto.getValue());
        entity.setUnit(dto.getUnitName());
        return toDto(repository.save(entity));
    }

    public void deleteMeasurement(Long id) {
        // Verify existence before deletion so a meaningful 404 is returned
        // rather than a silent no-op from deleteById on a missing record.
        findOrThrow(id);
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<QuantityDTO> getByType(String type) {
        return repository.findByMeasurementType(type).stream().map(this::toDto).toList();
    }

    // --- mapping helpers ---

    /**
     * Fetches an entity by id or throws {@link ResourceNotFoundException},
     * which is mapped to HTTP 404 by the global exception handler.
     */
    private QuantityMeasurementEntity findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Measurement not found with id: " + id));
    }

    /**
     * Maps DTO field names to their corresponding entity column names.
     * Note: DTO uses {@code operationType}/{@code unitName} while the entity
     * uses {@code operation}/{@code unit} — the renaming is intentional to
     * keep the API vocabulary decoupled from the persistence schema.
     */
    private QuantityMeasurementEntity toEntity(QuantityDTO dto) {
        QuantityMeasurementEntity e = new QuantityMeasurementEntity();
        e.setOperation(dto.getOperationType());
        e.setMeasurementType(dto.getMeasurementType());
        e.setValue(dto.getValue());
        e.setUnit(dto.getUnitName());
        return e;
    }

    /** Inverse of {@link #toEntity}: maps entity fields back to the DTO shape returned to callers. */
    private QuantityDTO toDto(QuantityMeasurementEntity e) {
        QuantityDTO dto = new QuantityDTO();
        dto.setValue(e.getValue());
        dto.setUnitName(e.getUnit());
        dto.setMeasurementType(e.getMeasurementType());
        dto.setOperationType(e.getOperation());
        return dto;
    }
}
