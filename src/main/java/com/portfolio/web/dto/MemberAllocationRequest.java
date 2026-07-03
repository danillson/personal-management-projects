package com.portfolio.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemberAllocationRequest {

    @NotNull(message = "ID externo do membro é obrigatório")
    private Long memberExternalId;
}
