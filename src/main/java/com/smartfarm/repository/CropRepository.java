package com.smartfarm.repository;

import com.smartfarm.entity.Crop;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CropRepository extends JpaRepository<Crop, Long> {
    boolean existsByCropNameAndSeason(String cropName, String season);
}
