package com.bridge.quanment.controller;

import com.bridge.quanment.model.dto.QuantityDTO;
import com.bridge.quanment.service.QuantityMeasurementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing CRUD endpoints for quantity measurements under the
 * base path {@code /measurements}. Input validation is enforced by {@code @Valid};
 * any constraint violations are handled centrally by {@link com.bridge.quanment.exception.GlobalExceptionHandler}.
 */
@RestController
@RequestMapping("/measurements")
@Tag(name = "Quantity Measurements", description = "CRUD operations for quantity measurements")
public class QuantityMeasurementController {

    private final QuantityMeasurementService service;

    public QuantityMeasurementController(QuantityMeasurementService service) {
        this.service = service;
    }

    @Operation(summary = "Create a new measurement")
    @PostMapping
    public ResponseEntity<QuantityDTO> create(@Valid @RequestBody QuantityDTO dto) {
        // Returns 201 Created with the persisted DTO in the response body.
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createMeasurement(dto));
    }

    @Operation(summary = "Get all measurements")
    @GetMapping
    public ResponseEntity<List<QuantityDTO>> getAll() {
        return ResponseEntity.ok(service.getAllMeasurements());
    }

    @Operation(summary = "Get a measurement by ID")
    @GetMapping("/{id}")
    public ResponseEntity<QuantityDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getMeasurementById(id));
    }

    @Operation(summary = "Update a measurement by ID")
    @PutMapping("/{id}")
    public ResponseEntity<QuantityDTO> update(@PathVariable Long id, @Valid @RequestBody QuantityDTO dto) {
        return ResponseEntity.ok(service.updateMeasurement(id, dto));
    }

    @Operation(summary = "Delete a measurement by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteMeasurement(id);
        // 204 No Content is the conventional response for a successful DELETE.
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Filter measurements by type")
    @GetMapping("/type/{type}")
    public ResponseEntity<List<QuantityDTO>> getByType(@PathVariable String type) {
        return ResponseEntity.ok(service.getByType(type));
    }
}
