package com.smartfarm.service;

import com.smartfarm.dto.CropRequest;
import com.smartfarm.dto.CropResponse;
import com.smartfarm.entity.Crop;
import com.smartfarm.exception.ResourceNotFoundException;
import com.smartfarm.repository.CropRepository;
import com.smartfarm.repository.ExpenseRepository;
import com.smartfarm.repository.SaleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class CropService {
    private final CropRepository crops;
    private final ExpenseRepository expenses;
    private final SaleRepository sales;

    public CropService(CropRepository crops, ExpenseRepository expenses, SaleRepository sales) {
        this.crops = crops;
        this.expenses = expenses;
        this.sales = sales;
    }

    public List<CropResponse> findAll() {
        return crops.findAll().stream().map(CropResponse::from).toList();
    }

    public CropResponse findById(Long id) {
        return CropResponse.from(getCrop(id));
    }

    public Crop getCrop(Long id) {
        return crops.findById(id).orElseThrow(() -> new ResourceNotFoundException("Crop", id));
    }

    public CropResponse create(CropRequest r) {
        Crop crop = new Crop(r.cropName().trim(), r.season().trim(), r.areaInAcres());
        return CropResponse.from(crops.save(crop));
    }

    public CropResponse update(Long id, CropRequest r) {
        Crop crop = getCrop(id);
        crop.update(r.cropName().trim(), r.season().trim(), r.areaInAcres());
        return CropResponse.from(crop);
    }

    public void delete(Long id) {
        Crop crop = getCrop(id);
        if (expenses.existsByCropId(id) || sales.existsByCropId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Delete this crop's expenses and sales before deleting the crop");
        }
        crops.delete(crop);
    }
}
