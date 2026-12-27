package com.smartfarm.service;

import com.smartfarm.dto.*;
import com.smartfarm.repository.CropRepository;
import com.smartfarm.repository.ExpenseRepository;
import com.smartfarm.repository.SaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final CropRepository crops;
    private final ExpenseRepository expenses;
    private final SaleRepository sales;
    private final CropService cropService;

    public DashboardService(CropRepository crops, ExpenseRepository expenses,
                            SaleRepository sales, CropService cropService) {
        this.crops = crops;
        this.expenses = expenses;
        this.sales = sales;
        this.cropService = cropService;
    }

    public DashboardResponse getDashboard() {
        BigDecimal spent = ProfitCalculator.orZero(expenses.sumAll());
        BigDecimal earned = ProfitCalculator.orZero(sales.sumAll());
        return new DashboardResponse(crops.count(), spent, earned, ProfitCalculator.profit(earned, spent));
    }

    public CropSummaryResponse getCropSummary(Long cropId) {
        CropResponse crop = cropService.findById(cropId);
        List<CategoryTotal> categories = expenses.totalsByCategory(cropId);
        BigDecimal spent = ProfitCalculator.total(categories.stream().map(CategoryTotal::total).toList());
        BigDecimal earned = ProfitCalculator.orZero(sales.sumByCropId(cropId));
        return new CropSummaryResponse(crop, categories, spent, earned, ProfitCalculator.profit(earned, spent));
    }
}
