package com.portfolio.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PortfolioReportResponse {

    private List<StatusCountSummary> projectsByStatus;
    private List<StatusBudgetSummary> totalBudgetByStatus;
    private double averageClosedProjectDurationDays;
    private long uniqueAllocatedMembers;
}
