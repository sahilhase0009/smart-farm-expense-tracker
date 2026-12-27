package com.smartfarm.repository;

import com.smartfarm.entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    List<Sale> findByCropIdOrderBySaleDateDesc(Long cropId);

    boolean existsByCropId(Long cropId);

    /** Returns null when there are no sales. */
    @Query("select sum(s.amount) from Sale s")
    BigDecimal sumAll();

    @Query("select sum(s.amount) from Sale s where s.crop.id = :cropId")
    BigDecimal sumByCropId(Long cropId);
}
