package com.portfolio.mapper;

import com.portfolio.domain.model.Project;
import com.portfolio.web.dto.ProjectRequest;
import com.portfolio.web.dto.ProjectResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = MemberMapper.class)
public interface ProjectMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "manager", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "allocations", ignore = true)
    Project toEntity(ProjectRequest request);

    @Mapping(target = "riskLevel", ignore = true)
    ProjectResponse toResponse(Project project);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "manager", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "allocations", ignore = true)
    void updateEntity(ProjectRequest request, @MappingTarget Project project);
}
