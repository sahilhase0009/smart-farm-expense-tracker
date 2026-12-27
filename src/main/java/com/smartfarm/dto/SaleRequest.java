package com.smartfarm.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record SaleRequest(
        @NotNull(message = "Crop is required") @Positive(message = "Crop ID must be positive") Long cropId,
        @NotNull(message = "Amount is required") @Positive(message = "Amount must be greater than zero")
        @Digits(integer = 10, fraction = 2, message = "Amount can have at most 2 decimal places")
        BigDecimal amount,
        @NotNull(message = "Date is required") LocalDate saleDate) {
}
