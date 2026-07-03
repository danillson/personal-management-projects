package com.portfolio.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberRoleTest {

    @Test
    @DisplayName("Deve interpretar atribuição funcionário com acento")
    void shouldParseFuncionarioWithAccent() {
        assertThat(MemberRole.fromExternalValue("funcionário")).isEqualTo(MemberRole.FUNCIONARIO);
    }

    @Test
    @DisplayName("Deve interpretar atribuição gerente")
    void shouldParseGerente() {
        assertThat(MemberRole.fromExternalValue("gerente")).isEqualTo(MemberRole.GERENTE);
    }

    @Test
    @DisplayName("Deve rejeitar atribuição inválida")
    void shouldRejectInvalidRole() {
        assertThatThrownBy(() -> MemberRole.fromExternalValue("estagiario"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
