package com.smartfarm;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Full application on H2 with no AI key. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FarmFlowTest {
    @Autowired MockMvc mvc;

    @Test
    void recordsMoneyAndCalculatesProfit() throws Exception {
        String crop = post201("/api/crops",
                "{\"cropName\":\"Tomato\",\"season\":\"Kharif 2026\",\"areaInAcres\":2}");
        int id = JsonPath.read(crop, "$.id");

        mvc.perform(post("/api/expenses").contentType(MediaType.APPLICATION_JSON).content(
                        "{\"cropId\":" + id + ",\"category\":\"SEEDS\",\"amount\":-5,\"expenseDate\":\"2026-07-01\"}"))
                .andExpect(status().isBadRequest());

        post201("/api/expenses", "{\"cropId\":" + id
                + ",\"category\":\"SEEDS\",\"amount\":10000,\"expenseDate\":\"2026-07-01\"}");
        post201("/api/sales", "{\"cropId\":" + id + ",\"amount\":16000,\"saleDate\":\"2026-10-01\"}");

        mvc.perform(get("/api/crops/" + id + "/summary"))
                .andExpect(jsonPath("$.totalExpenses").value(10000.0))
                .andExpect(jsonPath("$.profitOrLoss").value(6000.0));
        mvc.perform(get("/api/dashboard")).andExpect(jsonPath("$.totalCrops").value(1));
        mvc.perform(delete("/api/crops/" + id)).andExpect(status().isConflict());
        mvc.perform(post("/api/ai/advice/" + id)).andExpect(status().isServiceUnavailable());
    }

    private String post201(String url, String json) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
    }
}
