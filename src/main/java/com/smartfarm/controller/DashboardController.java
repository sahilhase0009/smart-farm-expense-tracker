package com.smartfarm.controller;

import com.smartfarm.dto.CropSummaryResponse;
import com.smartfarm.dto.DashboardResponse;
import com.smartfarm.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardController {
    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/api/dashboard")
    public DashboardResponse dashboard() {
        return service.getDashboard();
    }

    @GetMapping("/api/crops/{id}/summary")
    public CropSummaryResponse cropSummary(@PathVariable Long id) {
        return service.getCropSummary(id);
    }
}
