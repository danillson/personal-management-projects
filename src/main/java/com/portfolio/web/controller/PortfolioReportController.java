package com.portfolio.web.controller;

import com.portfolio.service.PortfolioReportService;
import com.portfolio.web.dto.PortfolioReportResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Relatórios", description = "Relatórios do portfólio")
@SecurityRequirement(name = "basicAuth")
public class PortfolioReportController {

    private final PortfolioReportService reportService;

    @GetMapping("/portfolio")
    @Operation(summary = "Relatório resumido do portfólio")
    public PortfolioReportResponse portfolioSummary() {
        return reportService.generate();
    }
}
