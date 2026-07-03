package com.portfolio.service;

import com.portfolio.domain.enums.ProjectStatus;
import com.portfolio.domain.model.Project;
import com.portfolio.repository.ProjectMemberRepository;
import com.portfolio.repository.ProjectRepository;
import com.portfolio.web.dto.PortfolioReportResponse;
import com.portfolio.web.dto.StatusBudgetSummary;
import com.portfolio.web.dto.StatusCountSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PortfolioReportService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;

    @Transactional(readOnly = true)
    public PortfolioReportResponse generate() {
        Map<ProjectStatus, Long> countByStatus = initCountMap();
        projectRepository.countProjectsByStatus().forEach(row ->
                countByStatus.put(row.getStatus(), row.getQuantity())
        );

        Map<ProjectStatus, BigDecimal> budgetByStatus = initBudgetMap();
        projectRepository.sumBudgetByStatus().forEach(row ->
                budgetByStatus.put(row.getStatus(), row.getTotalBudget())
        );

        List<StatusCountSummary> projectsByStatus = countByStatus.entrySet().stream()
                .map(e -> new StatusCountSummary(e.getKey(), e.getValue()))
                .toList();

        List<StatusBudgetSummary> budgetByStatusList = budgetByStatus.entrySet().stream()
                .map(e -> new StatusBudgetSummary(e.getKey(), e.getValue()))
                .toList();

        double averageDurationDays = calculateAverageClosedDuration();
        long uniqueMembers = projectMemberRepository.countDistinctAllocatedMembers();

        return PortfolioReportResponse.builder()
                .projectsByStatus(projectsByStatus)
                .totalBudgetByStatus(budgetByStatusList)
                .averageClosedProjectDurationDays(averageDurationDays)
                .uniqueAllocatedMembers(uniqueMembers)
                .build();
    }

    private double calculateAverageClosedDuration() {
        List<Project> closed = projectRepository.findByStatusAndActualEndDateIsNotNull(ProjectStatus.ENCERRADO);
        if (closed.isEmpty()) {
            return 0.0;
        }
        double totalDays = closed.stream()
                .mapToLong(p -> ChronoUnit.DAYS.between(p.getStartDate(), p.getActualEndDate()))
                .sum();
        return BigDecimal.valueOf(totalDays / closed.size())
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private Map<ProjectStatus, Long> initCountMap() {
        Map<ProjectStatus, Long> map = new EnumMap<>(ProjectStatus.class);
        Arrays.stream(ProjectStatus.values()).forEach(status -> map.put(status, 0L));
        return map;
    }

    private Map<ProjectStatus, BigDecimal> initBudgetMap() {
        Map<ProjectStatus, BigDecimal> map = new EnumMap<>(ProjectStatus.class);
        Arrays.stream(ProjectStatus.values()).forEach(status -> map.put(status, BigDecimal.ZERO));
        return map;
    }
}
