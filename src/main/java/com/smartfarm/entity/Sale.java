package com.smartfarm.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "sales")
public class Sale {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "crop_id", nullable = false)
    private Crop crop;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate saleDate;

    protected Sale() { }

    public Sale(Crop crop, BigDecimal amount, LocalDate saleDate) {
        update(crop, amount, saleDate);
    }

    public void update(Crop crop, BigDecimal amount, LocalDate saleDate) {
        this.crop = crop;
        this.amount = amount;
        this.saleDate = saleDate;
    }

    public Long getId() { return id; }
    public Crop getCrop() { return crop; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getSaleDate() { return saleDate; }
}
