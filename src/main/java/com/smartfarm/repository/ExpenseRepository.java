package com.smartfarm.repository;

import com.smartfarm.dto.CategoryTotal;
import com.smartfarm.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByCropIdOrderByExpenseDateDesc(Long cropId);

    boolean existsByCropId(Long cropId);

    /** Returns null when there are no expenses. */
    @Query("select sum(e.amount) from Expense e")
    BigDecimal sumAll();

    @Query("""
            select new com.smartfarm.dto.CategoryTotal(e.category, sum(e.amount))
            from Expense e where e.crop.id = :cropId
            group by e.category order by sum(e.amount) desc
            """)
    List<CategoryTotal> totalsByCategory(Long cropId);
}
