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
import com.portfolio.web.dto.MemberAllocationRequest;
import com.portfolio.web.dto.ProjectRequest;
import com.portfolio.web.dto.ProjectResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private ProjectMemberRepository projectMemberRepository;
    @Mock
    private ProjectMapper projectMapper;
    @Mock
    private MemberService memberService;
    @Mock
    private RiskCalculator riskCalculator;
    @Mock
    private ProjectStatusValidator statusValidator;
    @Mock
    private ProjectMemberValidator memberValidator;

    @InjectMocks
    private ProjectService projectService;

    @Test
    @DisplayName("Deve criar projeto com status padrão EM_ANALISE")
    void shouldCreateProjectSuccessfully() {
        ProjectRequest request = buildRequest();
        Member manager = gerente();
        Project entity = projectEntity(null, ProjectStatus.EM_ANALISE);
        Project saved = projectEntity(1L, ProjectStatus.EM_ANALISE);

        when(memberService.syncFromExternal(1L)).thenReturn(manager);
        when(projectMapper.toEntity(request)).thenReturn(entity);
        when(projectRepository.save(entity)).thenReturn(saved);
        when(projectMapper.toResponse(saved)).thenReturn(responseWithoutRisk(1L));
        when(riskCalculator.calculate(any(), any(), any())).thenReturn(RiskLevel.MEDIO);

        ProjectResponse result = projectService.create(request);

        assertThat(result.getRiskLevel()).isEqualTo(RiskLevel.MEDIO);
        assertThat(entity.getManager()).isEqualTo(manager);
        assertThat(entity.getStatus()).isEqualTo(ProjectStatus.EM_ANALISE);
    }

    @Test
    @DisplayName("Deve criar projeto com status informado")
    void shouldCreateProjectWithCustomStatus() {
        ProjectRequest request = buildRequest();
        request.setStatus(ProjectStatus.ANALISE_REALIZADA);
        Member manager = gerente();
        Project entity = projectEntity(null, ProjectStatus.EM_ANALISE);

        when(memberService.syncFromExternal(1L)).thenReturn(manager);
        when(projectMapper.toEntity(request)).thenReturn(entity);
        when(projectRepository.save(entity)).thenReturn(projectEntity(1L, ProjectStatus.ANALISE_REALIZADA));
        when(projectMapper.toResponse(any())).thenReturn(responseWithoutRisk(1L));
        when(riskCalculator.calculate(any(), any(), any())).thenReturn(RiskLevel.BAIXO);

        projectService.create(request);

        assertThat(entity.getStatus()).isEqualTo(ProjectStatus.ANALISE_REALIZADA);
    }

    @Test
    @DisplayName("Deve rejeitar criação com gerente que não é gerente")
    void shouldRejectManagerNotGerente() {
        ProjectRequest request = buildRequest();
        when(memberService.syncFromExternal(1L)).thenReturn(
                Member.builder().id(1L).role(MemberRole.FUNCIONARIO).build()
        );

        assertThatThrownBy(() -> projectService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("gerente");
    }

    @Test
    @DisplayName("Deve rejeitar datas inválidas na criação")
    void shouldRejectInvalidExpectedEndDate() {
        ProjectRequest request = buildRequest();
        request.setExpectedEndDate(LocalDate.of(2023, 1, 1));

        assertThatThrownBy(() -> projectService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Previsão de término");
    }

    @Test
    @DisplayName("Deve rejeitar data real de término anterior ao início")
    void shouldRejectInvalidActualEndDate() {
        ProjectRequest request = buildRequest();
        request.setActualEndDate(LocalDate.of(2023, 12, 1));

        assertThatThrownBy(() -> projectService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Data real de término");
    }

    @Test
    @DisplayName("Deve buscar projeto por ID")
    void shouldFindById() {
        Project project = projectEntity(1L, ProjectStatus.EM_ANALISE);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectMapper.toResponse(project)).thenReturn(responseWithoutRisk(1L));
        when(riskCalculator.calculate(any(), any(), any())).thenReturn(RiskLevel.BAIXO);

        ProjectResponse result = projectService.findById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getRiskLevel()).isEqualTo(RiskLevel.BAIXO);
    }

    @Test
    @DisplayName("Deve lançar exceção quando projeto não existir")
    void shouldThrowWhenProjectNotFound() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Projeto não encontrado");
    }

    @Test
    @DisplayName("Deve listar projetos paginados com filtros")
    void shouldFindAllPaged() {
        Project project = projectEntity(1L, ProjectStatus.EM_ANALISE);
        Page<Project> page = new PageImpl<>(java.util.List.of(project));
        when(projectRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
        when(projectMapper.toResponse(project)).thenReturn(responseWithoutRisk(1L));
        when(riskCalculator.calculate(any(), any(), any())).thenReturn(RiskLevel.MEDIO);

        Page<ProjectResponse> result = projectService.findAll(
                "Alpha", ProjectStatus.EM_ANALISE, 1L,
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31),
                Pageable.unpaged()
        );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getRiskLevel()).isEqualTo(RiskLevel.MEDIO);
    }

    @Test
    @DisplayName("Deve atualizar projeto sem alterar status")
    void shouldUpdateWithoutStatusChange() {
        ProjectRequest request = buildRequest();
        Project project = projectEntity(1L, ProjectStatus.EM_ANALISE);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberService.syncFromExternal(1L)).thenReturn(gerente());
        when(projectRepository.save(project)).thenReturn(project);
        when(projectMapper.toResponse(project)).thenReturn(responseWithoutRisk(1L));
        when(riskCalculator.calculate(any(), any(), any())).thenReturn(RiskLevel.BAIXO);

        projectService.update(1L, request);

        verify(projectMapper).updateEntity(request, project);
        verify(statusValidator, org.mockito.Mockito.never()).validateTransition(any(), any());
    }

    @Test
    @DisplayName("Deve atualizar status do projeto quando informado na requisição")
    void shouldUpdateWithStatusChange() {
        ProjectRequest request = buildRequest();
        request.setStatus(ProjectStatus.ANALISE_REALIZADA);
        Project project = projectEntity(1L, ProjectStatus.EM_ANALISE);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberService.syncFromExternal(1L)).thenReturn(gerente());
        when(projectRepository.save(project)).thenReturn(project);
        when(projectMapper.toResponse(project)).thenReturn(responseWithoutRisk(1L));
        when(riskCalculator.calculate(any(), any(), any())).thenReturn(RiskLevel.BAIXO);

        projectService.update(1L, request);

        verify(statusValidator).validateTransition(ProjectStatus.EM_ANALISE, ProjectStatus.ANALISE_REALIZADA);
        assertThat(project.getStatus()).isEqualTo(ProjectStatus.ANALISE_REALIZADA);
    }

    @Test
    @DisplayName("Não deve sobrescrever data real de término já informada ao encerrar")
    void shouldKeepExistingActualEndDateOnClose() {
        Project project = projectEntity(1L, ProjectStatus.EM_ANDAMENTO);
        LocalDate existingEnd = LocalDate.of(2024, 5, 10);
        project.setActualEndDate(existingEnd);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectMemberRepository.countByProjectId(1L)).thenReturn(1L);
        when(projectRepository.save(project)).thenReturn(project);
        when(projectMapper.toResponse(project)).thenReturn(responseWithoutRisk(1L));
        when(riskCalculator.calculate(any(), any(), any())).thenReturn(RiskLevel.BAIXO);

        projectService.updateStatus(1L, ProjectStatus.ENCERRADO);

        assertThat(project.getActualEndDate()).isEqualTo(existingEnd);
    }

    @Test
    @DisplayName("Deve atualizar status via endpoint dedicado e preencher data real ao encerrar")
    void shouldUpdateStatusAndSetActualEndDateOnClose() {
        Project project = projectEntity(1L, ProjectStatus.EM_ANDAMENTO);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectMemberRepository.countByProjectId(1L)).thenReturn(1L);
        when(projectRepository.save(project)).thenReturn(project);
        when(projectMapper.toResponse(project)).thenReturn(responseWithoutRisk(1L));
        when(riskCalculator.calculate(any(), any(), any())).thenReturn(RiskLevel.ALTO);

        projectService.updateStatus(1L, ProjectStatus.ENCERRADO);

        assertThat(project.getStatus()).isEqualTo(ProjectStatus.ENCERRADO);
        assertThat(project.getActualEndDate()).isEqualTo(LocalDate.now());
    }

    @ParameterizedTest
    @MethodSource("operationalStatusTransitions")
    @DisplayName("Deve rejeitar status operacional sem membros alocados")
    void shouldRejectActiveStatusWithoutMembers(ProjectStatus current, ProjectStatus target) {
        Project project = projectEntity(1L, current);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectMemberRepository.countByProjectId(1L)).thenReturn(0L);

        assertThatThrownBy(() -> projectService.updateStatus(1L, target))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("no mínimo 1 membro");
    }

    static java.util.stream.Stream<Arguments> operationalStatusTransitions() {
        return java.util.stream.Stream.of(
                Arguments.of(ProjectStatus.ANALISE_APROVADA, ProjectStatus.INICIADO),
                Arguments.of(ProjectStatus.INICIADO, ProjectStatus.PLANEJADO),
                Arguments.of(ProjectStatus.PLANEJADO, ProjectStatus.EM_ANDAMENTO),
                Arguments.of(ProjectStatus.EM_ANDAMENTO, ProjectStatus.ENCERRADO)
        );
    }

    @Test
    @DisplayName("Não deve validar transição quando status da requisição é igual ao atual")
    void shouldNotValidateTransitionWhenStatusUnchanged() {
        ProjectRequest request = buildRequest();
        request.setStatus(ProjectStatus.EM_ANALISE);
        Project project = projectEntity(1L, ProjectStatus.EM_ANALISE);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberService.syncFromExternal(1L)).thenReturn(gerente());
        when(projectRepository.save(project)).thenReturn(project);
        when(projectMapper.toResponse(project)).thenReturn(responseWithoutRisk(1L));
        when(riskCalculator.calculate(any(), any(), any())).thenReturn(RiskLevel.BAIXO);

        projectService.update(1L, request);

        verify(statusValidator, org.mockito.Mockito.never()).validateTransition(any(), any());
    }

    @Test
    @DisplayName("Deve excluir projeto em status permitido")
    void shouldDeleteWhenAllowed() {
        Project project = projectEntity(1L, ProjectStatus.EM_ANALISE);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        projectService.delete(1L);

        verify(statusValidator).validateDeletion(ProjectStatus.EM_ANALISE);
        verify(projectRepository).delete(project);
    }

    @Test
    @DisplayName("Deve alocar membro ao projeto")
    void shouldAllocateMember() {
        Project project = projectEntity(1L, ProjectStatus.EM_ANALISE);
        project.setAllocations(new ArrayList<>());
        Member employee = Member.builder().id(2L).role(MemberRole.FUNCIONARIO).build();

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberService.syncFromExternal(2L)).thenReturn(employee);
        when(projectMemberRepository.countByProjectId(1L)).thenReturn(0L);
        when(projectMapper.toResponse(project)).thenReturn(responseWithoutRisk(1L));
        when(riskCalculator.calculate(any(), any(), any())).thenReturn(RiskLevel.BAIXO);

        projectService.allocateMember(1L, new MemberAllocationRequest(2L));

        ArgumentCaptor<ProjectMember> captor = ArgumentCaptor.forClass(ProjectMember.class);
        verify(projectMemberRepository).save(captor.capture());
        assertThat(captor.getValue().getMember()).isEqualTo(employee);
        assertThat(captor.getValue().getProject()).isEqualTo(project);
    }

    @Test
    @DisplayName("Deve remover membro do projeto")
    void shouldRemoveMember() {
        Project project = projectEntity(1L, ProjectStatus.EM_ANALISE);
        Member employee = Member.builder().id(2L).build();
        ProjectMember allocation = ProjectMember.builder().project(project).member(employee).build();

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectMemberRepository.findByProjectIdAndMemberId(1L, 2L)).thenReturn(Optional.of(allocation));
        when(projectMemberRepository.countByProjectId(1L)).thenReturn(2L);
        when(projectMapper.toResponse(project)).thenReturn(responseWithoutRisk(1L));
        when(riskCalculator.calculate(any(), any(), any())).thenReturn(RiskLevel.BAIXO);

        projectService.removeMember(1L, 2L);

        verify(projectMemberRepository).delete(allocation);
    }

    @Test
    @DisplayName("Deve lançar exceção ao remover alocação inexistente")
    void shouldThrowWhenAllocationNotFound() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(projectEntity(1L, ProjectStatus.EM_ANALISE)));
        when(projectMemberRepository.findByProjectIdAndMemberId(1L, 2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.removeMember(1L, 2L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Alocação não encontrada");
    }

    private ProjectRequest buildRequest() {
        return ProjectRequest.builder()
                .name("Projeto Teste")
                .startDate(LocalDate.of(2024, 1, 1))
                .expectedEndDate(LocalDate.of(2024, 6, 1))
                .totalBudget(new BigDecimal("10000"))
                .managerExternalId(1L)
                .build();
    }

    private Member gerente() {
        return Member.builder().id(1L).role(MemberRole.GERENTE).build();
    }

    private Project projectEntity(Long id, ProjectStatus status) {
        return Project.builder()
                .id(id)
                .name("Projeto Teste")
                .startDate(LocalDate.of(2024, 1, 1))
                .expectedEndDate(LocalDate.of(2024, 6, 1))
                .totalBudget(new BigDecimal("10000"))
                .status(status)
                .build();
    }

    private ProjectResponse responseWithoutRisk(Long id) {
        return ProjectResponse.builder().id(id).build();
    }
}
