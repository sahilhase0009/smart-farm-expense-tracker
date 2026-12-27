package com.smartfarm.dto;

import java.math.BigDecimal;
import java.util.List;

public record CropSummaryResponse(CropResponse crop, List<CategoryTotal> categoryTotals,
                                  BigDecimal totalExpenses, BigDecimal totalSales, BigDecimal profitOrLoss) {
}
