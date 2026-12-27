package com.smartfarm.dto;

import com.smartfarm.entity.Category;
import com.smartfarm.entity.Expense;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseResponse(Long id, Long cropId, Category category, BigDecimal amount,
                              LocalDate expenseDate, String description) {
    public static ExpenseResponse from(Expense e) {
        return new ExpenseResponse(e.getId(), e.getCrop().getId(), e.getCategory(), e.getAmount(),
                e.getExpenseDate(), e.getDescription());
    }
}
