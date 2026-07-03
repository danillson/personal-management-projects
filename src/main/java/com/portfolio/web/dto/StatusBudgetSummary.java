package com.portfolio.web.dto;

import com.portfolio.domain.enums.ProjectStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatusBudgetSummary {

    private ProjectStatus status;
    private BigDecimal totalBudget;
}
