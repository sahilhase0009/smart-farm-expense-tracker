package com.smartfarm.dto;

import java.math.BigDecimal;

public record DashboardResponse(long totalCrops, BigDecimal totalExpenses, BigDecimal totalSales,
                                BigDecimal profitOrLoss) {
}
