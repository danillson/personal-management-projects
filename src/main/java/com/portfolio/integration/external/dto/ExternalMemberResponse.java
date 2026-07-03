package com.portfolio.integration.external.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExternalMemberResponse {

    private Long id;
    private String nome;
    private String atribuicao;
}
