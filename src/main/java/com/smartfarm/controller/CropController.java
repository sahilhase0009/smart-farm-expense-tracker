package com.smartfarm.controller;

import com.smartfarm.dto.CropRequest;
import com.smartfarm.dto.CropResponse;
import com.smartfarm.service.CropService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/crops")
public class CropController {
    private final CropService service;

    public CropController(CropService service) {
        this.service = service;
    }

    @GetMapping
    public List<CropResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public CropResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CropResponse create(@Valid @RequestBody CropRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public CropResponse update(@PathVariable Long id, @Valid @RequestBody CropRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
