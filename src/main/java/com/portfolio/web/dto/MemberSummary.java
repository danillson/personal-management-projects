package com.portfolio.web.dto;

import com.portfolio.domain.enums.MemberRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberSummary {

    private Long id;
    private Long externalId;
    private String name;
    private MemberRole role;
}
