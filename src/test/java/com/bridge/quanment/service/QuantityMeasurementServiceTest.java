package com.bridge.quanment.service;

import com.bridge.quanment.exception.ResourceNotFoundException;
import com.bridge.quanment.model.dto.QuantityDTO;
import com.bridge.quanment.model.entity.QuantityMeasurementEntity;
import com.bridge.quanment.repository.QuantityMeasurementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuantityMeasurementServiceTest {

    @Mock
    private QuantityMeasurementRepository repository;

    @InjectMocks
    private QuantityMeasurementService service;

    private QuantityMeasurementEntity entity;
    private QuantityDTO dto;

    @BeforeEach
    void setUp() {
        entity = new QuantityMeasurementEntity(1L, "ADD", "LENGTH", 5.0, "FEET", null, null);
        dto = new QuantityDTO(5.0, "FEET", "LENGTH", "ADD");
    }

    @Test
    void createMeasurement_shouldSaveAndReturnDto() {
        when(repository.save(any())).thenReturn(entity);

        QuantityDTO result = service.createMeasurement(dto);

        assertThat(result.getValue()).isEqualTo(5.0);
        assertThat(result.getUnitName()).isEqualTo("FEET");
        verify(repository, times(1)).save(any());
    }

    @Test
    void getMeasurementById_shouldReturnDto_whenFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));

        QuantityDTO result = service.getMeasurementById(1L);

        assertThat(result.getMeasurementType()).isEqualTo("LENGTH");
    }

    @Test
    void getMeasurementById_shouldThrow_whenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getMeasurementById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getAllMeasurements_shouldReturnList() {
        when(repository.findAll()).thenReturn(List.of(entity));

        List<QuantityDTO> results = service.getAllMeasurements();

        assertThat(results).hasSize(1);
    }

    @Test
    void deleteMeasurement_shouldDelete_whenFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));

        service.deleteMeasurement(1L);

        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void deleteMeasurement_shouldThrow_whenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteMeasurement(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getByType_shouldReturnFilteredResults() {
        when(repository.findByMeasurementType("LENGTH")).thenReturn(List.of(entity));

        List<QuantityDTO> results = service.getByType("LENGTH");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getMeasurementType()).isEqualTo("LENGTH");
    }
}
