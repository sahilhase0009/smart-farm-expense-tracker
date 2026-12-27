package com.smartfarm.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CropRequest(
        @NotBlank(message = "Crop name is required") @Size(max = 100) String cropName,
        @NotBlank(message = "Season is required") @Size(max = 50) String season,
        @NotNull(message = "Area is required") @Positive(message = "Area must be greater than zero")
        @Digits(integer = 8, fraction = 2, message = "Area can have at most 2 decimal places")
        BigDecimal areaInAcres) {
}
