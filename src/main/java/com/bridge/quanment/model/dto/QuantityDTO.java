package com.bridge.quanment.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object used for both create and update requests on quantity
 * measurements. Bean-validation annotations enforce input constraints before
 * the request reaches the service layer.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Payload for creating or updating a quantity measurement")
public class QuantityDTO {

    @Schema(description = "Numeric value of the measurement", example = "5.0")
    @NotNull(message = "value is required")
    @Positive(message = "value must be positive")
    private Double value;

    @Schema(description = "Unit of measurement", example = "FEET")
    @NotEmpty(message = "unitName is required")
    private String unitName;

    @Schema(description = "Category of measurement", example = "LENGTH")
    @NotEmpty(message = "measurementType is required")
    private String measurementType;

    @Schema(description = "Operation type", example = "ADD")
    @NotEmpty(message = "operationType is required")
    private String operationType;

}
