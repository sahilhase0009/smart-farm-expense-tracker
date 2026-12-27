package com.smartfarm.config;

import com.smartfarm.entity.*;
import com.smartfarm.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Demo records, loaded only with the "seed" profile. */
@Component
@Profile("seed")
public class SeedData implements CommandLineRunner {
    private final CropRepository crops;
    private final ExpenseRepository expenses;
    private final SaleRepository sales;

    public SeedData(CropRepository crops, ExpenseRepository expenses, SaleRepository sales) {
        this.crops = crops;
        this.expenses = expenses;
        this.sales = sales;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!crops.existsByCropNameAndSeason("Tomato", "Kharif 2026")) {
            Crop tomato = crops.save(new Crop("Tomato", "Kharif 2026", new BigDecimal("2")));
            addExpense(tomato, Category.SEEDS, "3000");
            addExpense(tomato, Category.FERTILIZER, "5000");
            addExpense(tomato, Category.LABOUR, "2000");
            sales.save(new Sale(tomato, new BigDecimal("16000"), LocalDate.now()));
        }
        if (!crops.existsByCropNameAndSeason("Wheat", "Rabi 2026")) {
            Crop wheat = crops.save(new Crop("Wheat", "Rabi 2026", new BigDecimal("3")));
            addExpense(wheat, Category.SEEDS, "4000");
            addExpense(wheat, Category.IRRIGATION, "2500");
            addExpense(wheat, Category.FUEL, "1500");
            sales.save(new Sale(wheat, new BigDecimal("6500"), LocalDate.now()));
        }
    }

    private void addExpense(Crop crop, Category category, String amount) {
        expenses.save(new Expense(crop, category, new BigDecimal(amount), LocalDate.now(), "Demo data"));
    }
}
