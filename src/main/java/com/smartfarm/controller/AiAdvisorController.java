package com.smartfarm.controller;

import com.smartfarm.dto.AiAdviceResponse;
import com.smartfarm.service.AiAdvisorService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiAdvisorController {
    private final AiAdvisorService service;

    public AiAdvisorController(AiAdvisorService service) {
        this.service = service;
    }

    @PostMapping("/advice/{cropId}")
    public AiAdviceResponse advice(@PathVariable Long cropId) {
        return service.getAdvice(cropId);
    }
}
