package com.smartfarm.service;

import com.smartfarm.dto.*;
import com.smartfarm.entity.*;
import com.smartfarm.exception.ResourceNotFoundException;
import com.smartfarm.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecordServiceTest {
    @Mock CropRepository crops;
    @Mock ExpenseRepository expenses;
    @Mock SaleRepository sales;
    @Mock CropService cropLookup;
    @InjectMocks CropService cropService;
    @InjectMocks ExpenseService expenseService;
    @InjectMocks SaleService saleService;

    private final Crop tomato = new Crop("Tomato", "Kharif 2026", new BigDecimal("2"));

    @Test
    void createsCrop() {
        when(crops.save(any(Crop.class))).thenAnswer(i -> i.getArgument(0));
        CropResponse saved = cropService.create(new CropRequest(" Tomato ", "Kharif 2026", BigDecimal.TWO));
        assertThat(saved.cropName()).isEqualTo("Tomato");
    }

    @Test
    void findsCrop() {
        when(crops.findById(1L)).thenReturn(Optional.of(tomato));
        assertThat(cropService.findById(1L).season()).isEqualTo("Kharif 2026");
    }

    @Test
    void rejectsMissingCrop() {
        when(crops.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> cropService.findById(99L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void addsExpense() {
        when(cropLookup.getCrop(1L)).thenReturn(tomato);
        when(expenses.save(any(Expense.class))).thenAnswer(i -> i.getArgument(0));
        ExpenseResponse saved = expenseService.create(new ExpenseRequest(
                1L, Category.SEEDS, new BigDecimal("3000"), LocalDate.now(), "Seeds"));
        assertThat(saved.amount()).isEqualByComparingTo("3000");
    }

    @Test
    void recordsSale() {
        when(cropLookup.getCrop(1L)).thenReturn(tomato);
        when(sales.save(any(Sale.class))).thenAnswer(i -> i.getArgument(0));
        SaleResponse saved = saleService.create(
                new SaleRequest(1L, new BigDecimal("16000"), LocalDate.now()));
        assertThat(saved.amount()).isEqualByComparingTo("16000");
    }
}
