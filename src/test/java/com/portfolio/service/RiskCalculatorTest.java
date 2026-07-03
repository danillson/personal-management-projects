package com.portfolio.service;

import com.portfolio.domain.enums.RiskLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class RiskCalculatorTest {

    private RiskCalculator riskCalculator;

    @BeforeEach
    void setUp() {
        riskCalculator = new RiskCalculator();
    }

    @Test
    @DisplayName("Deve classificar como BAIXO quando orçamento e prazo estão dentro dos limites")
    void shouldClassifyLowRisk() {
        RiskLevel risk = riskCalculator.calculate(
                new BigDecimal("50000"),
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 3, 1)
        );
        assertThat(risk).isEqualTo(RiskLevel.BAIXO);
    }

    @ParameterizedTest
    @CsvSource({
            "100001, 2024-01-01, 2024-02-01, MEDIO",
            "50000, 2024-01-01, 2024-05-01, MEDIO",
            "600001, 2024-01-01, 2024-02-01, ALTO",
            "50000, 2024-01-01, 2025-08-01, ALTO"
    })
    @DisplayName("Deve classificar risco conforme orçamento e prazo")
    void shouldClassifyRisk(String budget, String start, String end, String expected) {
        RiskLevel risk = riskCalculator.calculate(
                new BigDecimal(budget),
                LocalDate.parse(start),
                LocalDate.parse(end)
        );
        assertThat(risk).isEqualTo(RiskLevel.valueOf(expected));
    }

    @Test
    @DisplayName("Orçamento exatamente 100000 com prazo de 3 meses deve ser BAIXO")
    void shouldClassifyBoundaryLow() {
        RiskLevel risk = riskCalculator.calculate(
                new BigDecimal("100000"),
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 4, 1)
        );
        assertThat(risk).isEqualTo(RiskLevel.BAIXO);
    }

    @Test
    @DisplayName("Orçamento exatamente 500000 com prazo curto deve ser MEDIO")
    void shouldClassifyBoundaryMediumBudget() {
        RiskLevel risk = riskCalculator.calculate(
                new BigDecimal("500000"),
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 2, 1)
        );
        assertThat(risk).isEqualTo(RiskLevel.MEDIO);
    }

    @Test
    @DisplayName("Prazo exatamente 6 meses com orçamento baixo deve ser MEDIO")
    void shouldClassifyBoundaryMediumDuration() {
        RiskLevel risk = riskCalculator.calculate(
                new BigDecimal("50000"),
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 7, 1)
        );
        assertThat(risk).isEqualTo(RiskLevel.MEDIO);
    }

    @Test
    @DisplayName("Deve tratar data fim anterior ao início como prazo zero (BAIXO)")
    void shouldTreatEndBeforeStartAsZeroMonths() {
        RiskLevel risk = riskCalculator.calculate(
                new BigDecimal("50000"),
                LocalDate.of(2024, 6, 1),
                LocalDate.of(2024, 1, 1)
        );
        assertThat(risk).isEqualTo(RiskLevel.BAIXO);
    }

    @Test
    @DisplayName("Deve contabilizar fração de mês extra no cálculo de duração")
    void shouldRoundUpPartialMonth() {
        RiskLevel risk = riskCalculator.calculate(
                new BigDecimal("50000"),
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 4, 15)
        );
        assertThat(risk).isEqualTo(RiskLevel.MEDIO);
    }
}
