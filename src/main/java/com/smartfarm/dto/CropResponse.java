package com.smartfarm.dto;

import com.smartfarm.entity.Crop;
import java.math.BigDecimal;

public record CropResponse(Long id, String cropName, String season, BigDecimal areaInAcres) {
    public static CropResponse from(Crop c) {
        return new CropResponse(c.getId(), c.getCropName(), c.getSeason(), c.getAreaInAcres());
    }
}
