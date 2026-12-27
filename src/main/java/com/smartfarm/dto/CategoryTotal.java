package com.smartfarm.dto;

import com.smartfarm.entity.Category;
import java.math.BigDecimal;

public record CategoryTotal(Category category, BigDecimal total) {
}
