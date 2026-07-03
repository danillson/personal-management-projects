package com.portfolio.service;

import com.portfolio.domain.enums.MemberRole;
import com.portfolio.domain.model.Member;
import com.portfolio.exception.BusinessException;
import com.portfolio.repository.ProjectMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProjectMemberValidator {

    private static final int MIN_MEMBERS = 1;
    private static final int MAX_MEMBERS = 10;
    private static final int MAX_ACTIVE_PROJECTS_PER_MEMBER = 3;

    private final ProjectMemberRepository projectMemberRepository;

    public void validateMemberRole(Member member) {
        if (member.getRole() != MemberRole.FUNCIONARIO) {
            throw new BusinessException(
                    "Apenas membros com atribuição 'funcionário' podem ser alocados ao projeto"
            );
        }
    }

    public void validateAllocationCount(long currentCount) {
        if (currentCount >= MAX_MEMBERS) {
            throw new BusinessException("Um projeto pode ter no máximo " + MAX_MEMBERS + " membros alocados");
        }
    }

    public void validateMinimumMembers(long countAfterRemoval) {
        if (countAfterRemoval < MIN_MEMBERS) {
            throw new BusinessException("Um projeto deve ter no mínimo " + MIN_MEMBERS + " membro alocado");
        }
    }

    public void validateMemberActiveProjects(Long memberId, Long excludeProjectId) {
        long activeProjects = projectMemberRepository.countActiveProjectsByMemberId(memberId);
        if (excludeProjectId != null) {
            // count may include current project if re-associating; caller handles duplicate check separately
        }
        if (activeProjects >= MAX_ACTIVE_PROJECTS_PER_MEMBER) {
            throw new BusinessException(
                    "Membro já está alocado em " + MAX_ACTIVE_PROJECTS_PER_MEMBER
                            + " projetos ativos (máximo permitido)"
            );
        }
    }

    public void validateMemberNotAlreadyAllocated(Long projectId, Long memberId) {
        if (projectMemberRepository.existsByProjectIdAndMemberId(projectId, memberId)) {
            throw new BusinessException("Membro já está alocado neste projeto");
        }
    }
}
