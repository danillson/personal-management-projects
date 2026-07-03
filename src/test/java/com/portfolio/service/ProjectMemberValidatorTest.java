package com.portfolio.service;

import com.portfolio.domain.enums.MemberRole;
import com.portfolio.domain.model.Member;
import com.portfolio.exception.BusinessException;
import com.portfolio.repository.ProjectMemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectMemberValidatorTest {

    @Mock
    private ProjectMemberRepository projectMemberRepository;

    @InjectMocks
    private ProjectMemberValidator validator;

    @Test
    @DisplayName("Deve aceitar membro funcionário")
    void shouldAcceptEmployeeRole() {
        Member employee = Member.builder().role(MemberRole.FUNCIONARIO).build();
        assertThatCode(() -> validator.validateMemberRole(employee)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Deve rejeitar membro que não é funcionário")
    void shouldRejectNonEmployee() {
        Member gerente = Member.builder().role(MemberRole.GERENTE).build();
        assertThatThrownBy(() -> validator.validateMemberRole(gerente))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("funcionário");
    }

    @Test
    @DisplayName("Deve permitir alocação abaixo do máximo de membros")
    void shouldAllowAllocationBelowMax() {
        assertThatCode(() -> validator.validateAllocationCount(9)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Deve rejeitar quando projeto atinge máximo de membros")
    void shouldRejectMaxMembers() {
        assertThatThrownBy(() -> validator.validateAllocationCount(10))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("máximo");
    }

    @Test
    @DisplayName("Deve permitir remoção mantendo o mínimo de membros")
    void shouldAllowMinimumMembers() {
        assertThatCode(() -> validator.validateMinimumMembers(1)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Deve rejeitar remoção abaixo do mínimo")
    void shouldRejectBelowMinimum() {
        assertThatThrownBy(() -> validator.validateMinimumMembers(0))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("mínimo");
    }

    @Test
    @DisplayName("Deve rejeitar membro com 3 projetos ativos")
    void shouldRejectMaxActiveProjects() {
        when(projectMemberRepository.countActiveProjectsByMemberId(1L)).thenReturn(3L);
        assertThatThrownBy(() -> validator.validateMemberActiveProjects(1L, 5L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("3 projetos ativos");
    }

    @Test
    @DisplayName("Deve permitir alocação quando abaixo do limite de projetos ativos")
    void shouldAllowAllocationWithinLimit() {
        when(projectMemberRepository.countActiveProjectsByMemberId(1L)).thenReturn(2L);
        assertThatCode(() -> validator.validateMemberActiveProjects(1L, 5L))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Deve rejeitar membro já alocado no projeto")
    void shouldRejectDuplicateAllocation() {
        when(projectMemberRepository.existsByProjectIdAndMemberId(1L, 2L)).thenReturn(true);
        assertThatThrownBy(() -> validator.validateMemberNotAlreadyAllocated(1L, 2L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("já está alocado");
    }

    @Test
    @DisplayName("Deve permitir membro ainda não alocado no projeto")
    void shouldAllowNewAllocation() {
        when(projectMemberRepository.existsByProjectIdAndMemberId(1L, 2L)).thenReturn(false);
        assertThatCode(() -> validator.validateMemberNotAlreadyAllocated(1L, 2L))
                .doesNotThrowAnyException();
    }
}
