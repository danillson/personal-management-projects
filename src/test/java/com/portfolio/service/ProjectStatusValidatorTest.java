package com.portfolio.service;

import com.portfolio.domain.enums.ProjectStatus;
import com.portfolio.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProjectStatusValidatorTest {

    private ProjectStatusValidator validator;

    @BeforeEach
    void setUp() {
        validator = new ProjectStatusValidator();
    }

    @Test
    @DisplayName("Deve validar transição sequencial")
    void shouldValidateValidTransition() {
        assertThatCode(() -> validator.validateTransition(ProjectStatus.EM_ANALISE, ProjectStatus.ANALISE_REALIZADA))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Deve rejeitar transição inválida")
    void shouldRejectInvalidTransition() {
        assertThatThrownBy(() -> validator.validateTransition(ProjectStatus.EM_ANALISE, ProjectStatus.INICIADO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Transição de status inválida");
    }

    @Test
    @DisplayName("Deve rejeitar exclusão em status bloqueado")
    void shouldRejectDeletion() {
        assertThatThrownBy(() -> validator.validateDeletion(ProjectStatus.INICIADO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("não pode ser excluído");
    }

    @Test
    @DisplayName("Deve rejeitar transição para o mesmo status")
    void shouldRejectSameStatusTransition() {
        assertThatThrownBy(() -> validator.validateTransition(ProjectStatus.EM_ANALISE, ProjectStatus.EM_ANALISE))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("já está no status");
    }

    @Test
    @DisplayName("Deve permitir cancelamento a partir de status ativo")
    void shouldAllowCancelTransition() {
        assertThatCode(() -> validator.validateTransition(ProjectStatus.EM_ANDAMENTO, ProjectStatus.CANCELADO))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Deve permitir exclusão em status cancelado")
    void shouldAllowDeletionWhenCancelled() {
        assertThatCode(() -> validator.validateDeletion(ProjectStatus.CANCELADO))
                .doesNotThrowAnyException();
    }
}
