package com.smartfarm.dto;

import com.smartfarm.entity.Sale;
import java.math.BigDecimal;
import java.time.LocalDate;

public record SaleResponse(Long id, Long cropId, BigDecimal amount, LocalDate saleDate) {
    public static SaleResponse from(Sale s) {
        return new SaleResponse(s.getId(), s.getCrop().getId(), s.getAmount(), s.getSaleDate());
    }
}
