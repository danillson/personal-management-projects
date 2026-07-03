package com.portfolio.service;

import com.portfolio.domain.enums.ProjectStatus;
import com.portfolio.domain.model.Project;
import com.portfolio.repository.ProjectMemberRepository;
import com.portfolio.repository.ProjectRepository;
import com.portfolio.web.dto.PortfolioReportResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PortfolioReportServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectMemberRepository projectMemberRepository;

    @InjectMocks
    private PortfolioReportService reportService;

    @Test
    @DisplayName("Deve gerar relatório completo com agregações por status")
    void shouldGenerateFullReport() {
        ProjectRepository.StatusCountProjection countProjection = mock(ProjectRepository.StatusCountProjection.class);
        when(countProjection.getStatus()).thenReturn(ProjectStatus.EM_ANALISE);
        when(countProjection.getQuantity()).thenReturn(2L);

        ProjectRepository.StatusBudgetProjection budgetProjection = mock(ProjectRepository.StatusBudgetProjection.class);
        when(budgetProjection.getStatus()).thenReturn(ProjectStatus.EM_ANALISE);
        when(budgetProjection.getTotalBudget()).thenReturn(new BigDecimal("300000"));

        when(projectRepository.countProjectsByStatus()).thenReturn(List.of(countProjection));
        when(projectRepository.sumBudgetByStatus()).thenReturn(List.of(budgetProjection));
        when(projectMemberRepository.countDistinctAllocatedMembers()).thenReturn(4L);
        when(projectRepository.findByStatusAndActualEndDateIsNotNull(ProjectStatus.ENCERRADO))
                .thenReturn(List.of(
                        Project.builder()
                                .startDate(LocalDate.of(2024, 1, 1))
                                .actualEndDate(LocalDate.of(2024, 1, 11))
                                .build(),
                        Project.builder()
                                .startDate(LocalDate.of(2024, 1, 1))
                                .actualEndDate(LocalDate.of(2024, 1, 21))
                                .build()
                ));

        PortfolioReportResponse report = reportService.generate();

        assertThat(report.getAverageClosedProjectDurationDays()).isEqualTo(15.0);
        assertThat(report.getUniqueAllocatedMembers()).isEqualTo(4L);
        assertThat(report.getProjectsByStatus()).hasSize(ProjectStatus.values().length);
        assertThat(report.getProjectsByStatus().stream()
                .filter(s -> s.getStatus() == ProjectStatus.EM_ANALISE)
                .findFirst()
                .orElseThrow()
                .getQuantity()).isEqualTo(2L);
        assertThat(report.getTotalBudgetByStatus().stream()
                .filter(s -> s.getStatus() == ProjectStatus.EM_ANALISE)
                .findFirst()
                .orElseThrow()
                .getTotalBudget()).isEqualByComparingTo(new BigDecimal("300000"));
    }

    @Test
    @DisplayName("Deve retornar média zero quando não há projetos encerrados")
    void shouldReturnZeroAverageWhenNoClosedProjects() {
        when(projectRepository.countProjectsByStatus()).thenReturn(List.of());
        when(projectRepository.sumBudgetByStatus()).thenReturn(List.of());
        when(projectMemberRepository.countDistinctAllocatedMembers()).thenReturn(0L);
        when(projectRepository.findByStatusAndActualEndDateIsNotNull(ProjectStatus.ENCERRADO))
                .thenReturn(List.of());

        PortfolioReportResponse report = reportService.generate();

        assertThat(report.getAverageClosedProjectDurationDays()).isZero();
        assertThat(report.getUniqueAllocatedMembers()).isZero();
        assertThat(report.getProjectsByStatus()).hasSize(ProjectStatus.values().length);
    }
}
