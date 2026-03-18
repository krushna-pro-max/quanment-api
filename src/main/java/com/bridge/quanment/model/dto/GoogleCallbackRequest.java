package com.bridge.quanment.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Data transfer object for Google OAuth2 callback request.
 */
@Data
public class GoogleCallbackRequest {

    @NotBlank(message = "Authorization code is required")
    private String code;
}
