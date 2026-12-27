package com.smartfarm.controller;

import com.smartfarm.exception.ResourceNotFoundException;
import com.smartfarm.service.CropService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CropController.class)
class CropControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean CropService service;

    @Test
    void returns404ForMissingCrop() throws Exception {
        when(service.findById(9L)).thenThrow(new ResourceNotFoundException("Crop", 9L));
        mvc.perform(get("/api/crops/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Crop not found with id 9"));
    }

    @Test
    void returns400ForNegativeArea() throws Exception {
        mvc.perform(post("/api/crops").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cropName\":\"Rice\",\"season\":\"Kharif\",\"areaInAcres\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.areaInAcres").exists());
    }
}
