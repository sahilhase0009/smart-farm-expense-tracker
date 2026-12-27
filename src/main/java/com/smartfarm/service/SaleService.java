package com.smartfarm.service;

import com.smartfarm.dto.SaleRequest;
import com.smartfarm.dto.SaleResponse;
import com.smartfarm.entity.Sale;
import com.smartfarm.exception.ResourceNotFoundException;
import com.smartfarm.repository.SaleRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SaleService {
    private final SaleRepository sales;
    private final CropService cropService;

    public SaleService(SaleRepository sales, CropService cropService) {
        this.sales = sales;
        this.cropService = cropService;
    }

    public List<SaleResponse> findAll(Long cropId) {
        List<Sale> found;
        if (cropId == null) {
            found = sales.findAll(Sort.by(Sort.Direction.DESC, "saleDate"));
        } else {
            cropService.getCrop(cropId);
            found = sales.findByCropIdOrderBySaleDateDesc(cropId);
        }
        return found.stream().map(SaleResponse::from).toList();
    }

    public SaleResponse create(SaleRequest r) {
        Sale sale = new Sale(cropService.getCrop(r.cropId()), r.amount(), r.saleDate());
        return SaleResponse.from(sales.save(sale));
    }

    public SaleResponse update(Long id, SaleRequest r) {
        Sale sale = getSale(id);
        sale.update(cropService.getCrop(r.cropId()), r.amount(), r.saleDate());
        return SaleResponse.from(sale);
    }

    public void delete(Long id) {
        sales.delete(getSale(id));
    }

    private Sale getSale(Long id) {
        return sales.findById(id).orElseThrow(() -> new ResourceNotFoundException("Sale", id));
    }
}
