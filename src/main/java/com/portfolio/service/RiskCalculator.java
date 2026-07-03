package com.portfolio.service;

import com.portfolio.domain.enums.RiskLevel;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class RiskCalculator {

    private static final BigDecimal LOW_BUDGET_MAX = new BigDecimal("100000.00");
    private static final BigDecimal MEDIUM_BUDGET_MAX = new BigDecimal("500000.00");
    private static final long LOW_DURATION_MONTHS = 3;
    private static final long HIGH_DURATION_MONTHS = 6;

    public RiskLevel calculate(BigDecimal budget, LocalDate startDate, LocalDate expectedEndDate) {
        long months = monthsBetween(startDate, expectedEndDate);

        if (budget.compareTo(MEDIUM_BUDGET_MAX) > 0 || months > HIGH_DURATION_MONTHS) {
            return RiskLevel.ALTO;
        }
        if ((budget.compareTo(LOW_BUDGET_MAX) > 0 && budget.compareTo(MEDIUM_BUDGET_MAX) <= 0)
                || (months > LOW_DURATION_MONTHS && months <= HIGH_DURATION_MONTHS)) {
            return RiskLevel.MEDIO;
        }
        return RiskLevel.BAIXO;
    }

    private long monthsBetween(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            return 0;
        }
        long months = ChronoUnit.MONTHS.between(start, end);
        LocalDate plusMonths = start.plusMonths(months);
        if (plusMonths.isBefore(end)) {
            months++;
        }
        return months;
    }
}
