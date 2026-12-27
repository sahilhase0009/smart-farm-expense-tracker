package com.smartfarm.service;

import com.smartfarm.dto.ExpenseRequest;
import com.smartfarm.dto.ExpenseResponse;
import com.smartfarm.entity.Expense;
import com.smartfarm.exception.ResourceNotFoundException;
import com.smartfarm.repository.ExpenseRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ExpenseService {
    private final ExpenseRepository expenses;
    private final CropService cropService;

    public ExpenseService(ExpenseRepository expenses, CropService cropService) {
        this.expenses = expenses;
        this.cropService = cropService;
    }

    public List<ExpenseResponse> findAll(Long cropId) {
        List<Expense> found;
        if (cropId == null) {
            found = expenses.findAll(Sort.by(Sort.Direction.DESC, "expenseDate"));
        } else {
            cropService.getCrop(cropId);
            found = expenses.findByCropIdOrderByExpenseDateDesc(cropId);
        }
        return found.stream().map(ExpenseResponse::from).toList();
    }

    public ExpenseResponse findById(Long id) {
        return ExpenseResponse.from(getExpense(id));
    }

    public ExpenseResponse create(ExpenseRequest r) {
        Expense expense = new Expense(cropService.getCrop(r.cropId()), r.category(), r.amount(),
                r.expenseDate(), r.description());
        return ExpenseResponse.from(expenses.save(expense));
    }

    public ExpenseResponse update(Long id, ExpenseRequest r) {
        Expense expense = getExpense(id);
        expense.update(cropService.getCrop(r.cropId()), r.category(), r.amount(),
                r.expenseDate(), r.description());
        return ExpenseResponse.from(expense);
    }

    public void delete(Long id) {
        expenses.delete(getExpense(id));
    }

    private Expense getExpense(Long id) {
        return expenses.findById(id).orElseThrow(() -> new ResourceNotFoundException("Expense", id));
    }
}
