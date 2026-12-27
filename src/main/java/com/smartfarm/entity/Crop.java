package com.smartfarm.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "crops")
public class Crop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String cropName;

    @Column(nullable = false, length = 50)
    private String season;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal areaInAcres;

    protected Crop() { }

    public Crop(String cropName, String season, BigDecimal areaInAcres) {
        update(cropName, season, areaInAcres);
    }

    public void update(String cropName, String season, BigDecimal areaInAcres) {
        this.cropName = cropName;
        this.season = season;
        this.areaInAcres = areaInAcres;
    }

    public Long getId() { return id; }
    public String getCropName() { return cropName; }
    public String getSeason() { return season; }
    public BigDecimal getAreaInAcres() { return areaInAcres; }
}
