package com.portfolio.web.dto;

import com.portfolio.domain.enums.ProjectStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatusCountSummary {

    private ProjectStatus status;
    private long quantity;
}
