package com.portfolio.service;

import com.portfolio.domain.enums.ProjectStatus;
import com.portfolio.exception.BusinessException;
import org.springframework.stereotype.Component;

@Component
public class ProjectStatusValidator {

    public void validateTransition(ProjectStatus current, ProjectStatus target) {
        if (current == target) {
            throw new BusinessException("O projeto já está no status informado");
        }
        if (!current.canTransitionTo(target)) {
            throw new BusinessException(
                    "Transição de status inválida: não é permitido pular etapas. "
                            + "Status atual: " + current + ", solicitado: " + target
            );
        }
    }

    public void validateDeletion(ProjectStatus status) {
        if (!status.isDeletable()) {
            throw new BusinessException(
                    "Projeto não pode ser excluído no status atual: " + status
            );
        }
    }
}
