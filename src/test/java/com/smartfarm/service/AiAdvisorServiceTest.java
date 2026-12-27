package com.smartfarm.service;

import com.smartfarm.dto.*;
import com.smartfarm.entity.Category;
import com.smartfarm.exception.AiUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.ObjectProvider;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiAdvisorServiceTest {
    @Mock DashboardService dashboard;
    @Mock ObjectProvider<ChatModel> provider;
    @Mock ChatModel model;

    @BeforeEach
    void summary() {
        when(dashboard.getCropSummary(1L)).thenReturn(new CropSummaryResponse(
                new CropResponse(1L, "Tomato", "Kharif 2026", BigDecimal.TWO),
                List.of(new CategoryTotal(Category.SEEDS, new BigDecimal("3000"))),
                new BigDecimal("3000"), BigDecimal.ZERO, new BigDecimal("-3000")));
    }

    @Test
    void reportsUnavailableWhenAiIsDisabled() {
        AiAdvisorService service = new AiAdvisorService(dashboard, provider);
        assertThatThrownBy(() -> service.getAdvice(1L)).isInstanceOf(AiUnavailableException.class);
    }

    @Test
    void hidesProviderErrors() {
        when(provider.getIfAvailable()).thenReturn(model);
        when(model.call(any(Prompt.class))).thenThrow(new RuntimeException("secret provider detail"));
        AiAdvisorService service = new AiAdvisorService(dashboard, provider);
        assertThatThrownBy(() -> service.getAdvice(1L))
                .isInstanceOf(AiUnavailableException.class)
                .hasMessageNotContaining("secret");
    }
}
