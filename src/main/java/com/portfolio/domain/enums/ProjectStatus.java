package com.portfolio.domain.enums;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public enum ProjectStatus {
    EM_ANALISE,
    ANALISE_REALIZADA,
    ANALISE_APROVADA,
    INICIADO,
    PLANEJADO,
    EM_ANDAMENTO,
    ENCERRADO,
    CANCELADO;

    private static final List<ProjectStatus> SEQUENCE = List.of(
            EM_ANALISE,
            ANALISE_REALIZADA,
            ANALISE_APROVADA,
            INICIADO,
            PLANEJADO,
            EM_ANDAMENTO,
            ENCERRADO
    );

    public boolean isDeletable() {
        return this != INICIADO && this != EM_ANDAMENTO && this != ENCERRADO;
    }

    public boolean isActiveForMemberAllocation() {
        return this != ENCERRADO && this != CANCELADO;
    }

    public Optional<ProjectStatus> nextInSequence() {
        int index = SEQUENCE.indexOf(this);
        if (index < 0 || index >= SEQUENCE.size() - 1) {
            return Optional.empty();
        }
        return Optional.of(SEQUENCE.get(index + 1));
    }

    public boolean canTransitionTo(ProjectStatus target) {
        if (target == CANCELADO) {
            return this != CANCELADO && this != ENCERRADO;
        }
        if (this == CANCELADO || this == ENCERRADO) {
            return false;
        }
        return nextInSequence().map(next -> next == target).orElse(false);
    }

    public static boolean isValidStatus(String value) {
        return Arrays.stream(values()).anyMatch(status -> status.name().equalsIgnoreCase(value));
    }
}
