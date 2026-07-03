package com.portfolio.service;

import com.portfolio.domain.enums.MemberRole;
import com.portfolio.domain.enums.ProjectStatus;
import com.portfolio.domain.enums.RiskLevel;
import com.portfolio.domain.model.Member;
import com.portfolio.domain.model.Project;
import com.portfolio.domain.model.ProjectMember;
import com.portfolio.exception.BusinessException;
import com.portfolio.exception.ResourceNotFoundException;
import com.portfolio.mapper.ProjectMapper;
import com.portfolio.repository.ProjectMemberRepository;
import com.portfolio.repository.ProjectRepository;
import com.portfolio.repository.specification.ProjectSpecification;
import com.portfolio.web.dto.MemberAllocationRequest;
import com.portfolio.web.dto.ProjectRequest;
import com.portfolio.web.dto.ProjectResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectMapper projectMapper;
    private final MemberService memberService;
    private final RiskCalculator riskCalculator;
    private final ProjectStatusValidator statusValidator;
    private final ProjectMemberValidator memberValidator;

    @Transactional
    public ProjectResponse create(ProjectRequest request) {
        validateDates(request.getStartDate(), request.getExpectedEndDate(), request.getActualEndDate());
        Member manager = memberService.syncFromExternal(request.getManagerExternalId());
        validateManagerRole(manager);

        Project project = projectMapper.toEntity(request);
        project.setManager(manager);
        project.setStatus(request.getStatus() != null ? request.getStatus() : ProjectStatus.EM_ANALISE);

        Project saved = projectRepository.save(project);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ProjectResponse findById(Long id) {
        return toResponse(getProject(id));
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> findAll(
            String name,
            ProjectStatus status,
            Long managerId,
            LocalDate startDateFrom,
            LocalDate startDateTo,
            Pageable pageable
    ) {
        Specification<Project> spec = ProjectSpecification.withFilters(
                name, status, managerId, startDateFrom, startDateTo
        );
        return projectRepository.findAll(spec, pageable).map(this::toResponse);
    }

    @Transactional
    public ProjectResponse update(Long id, ProjectRequest request) {
        validateDates(request.getStartDate(), request.getExpectedEndDate(), request.getActualEndDate());
        Project project = getProject(id);
        Member manager = memberService.syncFromExternal(request.getManagerExternalId());
        validateManagerRole(manager);

        projectMapper.updateEntity(request, project);
        project.setManager(manager);
        if (request.getStatus() != null && request.getStatus() != project.getStatus()) {
            statusValidator.validateTransition(project.getStatus(), request.getStatus());
            project.setStatus(request.getStatus());
        }

        return toResponse(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponse updateStatus(Long id, ProjectStatus newStatus) {
        Project project = getProject(id);
        statusValidator.validateTransition(project.getStatus(), newStatus);
        project.setStatus(newStatus);
        if (newStatus == ProjectStatus.ENCERRADO && project.getActualEndDate() == null) {
            project.setActualEndDate(LocalDate.now());
        }
        validateMemberCountForActiveStatus(project);
        return toResponse(projectRepository.save(project));
    }

    @Transactional
    public void delete(Long id) {
        Project project = getProject(id);
        statusValidator.validateDeletion(project.getStatus());
        projectRepository.delete(project);
    }

    @Transactional
    public ProjectResponse allocateMember(Long projectId, MemberAllocationRequest request) {
        Project project = getProject(projectId);
        Member member = memberService.syncFromExternal(request.getMemberExternalId());

        memberValidator.validateMemberRole(member);
        memberValidator.validateMemberNotAlreadyAllocated(projectId, member.getId());
        memberValidator.validateAllocationCount(projectMemberRepository.countByProjectId(projectId));
        memberValidator.validateMemberActiveProjects(member.getId(), projectId);

        ProjectMember allocation = ProjectMember.builder()
                .project(project)
                .member(member)
                .build();
        project.getAllocations().add(allocation);
        projectMemberRepository.save(allocation);
        return toResponse(project);
    }

    @Transactional
    public ProjectResponse removeMember(Long projectId, Long memberId) {
        Project project = getProject(projectId);
        ProjectMember allocation = projectMemberRepository.findByProjectIdAndMemberId(projectId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Alocação não encontrada"));

        long countAfter = projectMemberRepository.countByProjectId(projectId) - 1;
        memberValidator.validateMinimumMembers(countAfter);

        projectMemberRepository.delete(allocation);
        return toResponse(project);
    }

    private Project getProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projeto não encontrado: " + id));
    }

    private void validateManagerRole(Member manager) {
        if (manager.getRole() != MemberRole.GERENTE) {
            throw new BusinessException("O gerente responsável deve possuir atribuição 'gerente'");
        }
    }

    private void validateDates(LocalDate start, LocalDate expectedEnd, LocalDate actualEnd) {
        if (expectedEnd.isBefore(start)) {
            throw new BusinessException("Previsão de término não pode ser anterior à data de início");
        }
        if (actualEnd != null && actualEnd.isBefore(start)) {
            throw new BusinessException("Data real de término não pode ser anterior à data de início");
        }
    }

    private void validateMemberCountForActiveStatus(Project project) {
        if (project.getStatus() == ProjectStatus.INICIADO
                || project.getStatus() == ProjectStatus.PLANEJADO
                || project.getStatus() == ProjectStatus.EM_ANDAMENTO
                || project.getStatus() == ProjectStatus.ENCERRADO) {
            long count = projectMemberRepository.countByProjectId(project.getId());
            if (count < 1) {
                throw new BusinessException(
                        "Projeto deve ter no mínimo 1 membro alocado para o status: " + project.getStatus()
                );
            }
        }
    }

    private ProjectResponse toResponse(Project project) {
        ProjectResponse response = projectMapper.toResponse(project);
        RiskLevel risk = riskCalculator.calculate(
                project.getTotalBudget(),
                project.getStartDate(),
                project.getExpectedEndDate()
        );
        response.setRiskLevel(risk);
        return response;
    }
}
