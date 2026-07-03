package com.portfolio.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectStatusTest {

    @Test
    @DisplayName("Deve permitir transição sequencial válida")
    void shouldAllowSequentialTransition() {
        assertThat(ProjectStatus.EM_ANALISE.canTransitionTo(ProjectStatus.ANALISE_REALIZADA)).isTrue();
        assertThat(ProjectStatus.ANALISE_REALIZADA.canTransitionTo(ProjectStatus.ANALISE_APROVADA)).isTrue();
        assertThat(ProjectStatus.EM_ANDAMENTO.canTransitionTo(ProjectStatus.ENCERRADO)).isTrue();
    }

    @Test
    @DisplayName("Não deve permitir pular etapas")
    void shouldNotAllowSkippingSteps() {
        assertThat(ProjectStatus.EM_ANALISE.canTransitionTo(ProjectStatus.INICIADO)).isFalse();
        assertThat(ProjectStatus.ANALISE_REALIZADA.canTransitionTo(ProjectStatus.EM_ANDAMENTO)).isFalse();
    }

    @Test
    @DisplayName("Cancelado pode ser aplicado a qualquer momento exceto encerrado ou já cancelado")
    void shouldAllowCancelFromAnyActiveStatus() {
        assertThat(ProjectStatus.EM_ANALISE.canTransitionTo(ProjectStatus.CANCELADO)).isTrue();
        assertThat(ProjectStatus.EM_ANDAMENTO.canTransitionTo(ProjectStatus.CANCELADO)).isTrue();
        assertThat(ProjectStatus.ENCERRADO.canTransitionTo(ProjectStatus.CANCELADO)).isFalse();
        assertThat(ProjectStatus.CANCELADO.canTransitionTo(ProjectStatus.CANCELADO)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(value = ProjectStatus.class, names = {"INICIADO", "EM_ANDAMENTO", "ENCERRADO"})
    @DisplayName("Status iniciado, em andamento e encerrado não permitem exclusão")
    void shouldNotBeDeletable(ProjectStatus status) {
        assertThat(status.isDeletable()).isFalse();
    }

    @Test
    @DisplayName("Demais status permitem exclusão")
    void shouldBeDeletableForEarlyStatuses() {
        assertThat(ProjectStatus.EM_ANALISE.isDeletable()).isTrue();
        assertThat(ProjectStatus.CANCELADO.isDeletable()).isTrue();
    }
}
