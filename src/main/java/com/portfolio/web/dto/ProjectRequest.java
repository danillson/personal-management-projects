package com.portfolio.web.dto;

import com.portfolio.domain.enums.ProjectStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectRequest {

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 255)
    private String name;

    @NotNull(message = "Data de início é obrigatória")
    private LocalDate startDate;

    @NotNull(message = "Previsão de término é obrigatória")
    private LocalDate expectedEndDate;

    private LocalDate actualEndDate;

    @NotNull(message = "Orçamento total é obrigatório")
    @DecimalMin(value = "0.01", message = "Orçamento deve ser maior que zero")
    private BigDecimal totalBudget;

    private String description;

    @NotNull(message = "Gerente responsável é obrigatório")
    private Long managerExternalId;

    private ProjectStatus status;
}
