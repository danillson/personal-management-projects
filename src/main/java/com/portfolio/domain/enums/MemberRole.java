package com.portfolio.domain.enums;

public enum MemberRole {
    FUNCIONARIO("funcionario"),
    GERENTE("gerente");

    private final String externalValue;

    MemberRole(String externalValue) {
        this.externalValue = externalValue;
    }

    public String getExternalValue() {
        return externalValue;
    }

    public static MemberRole fromExternalValue(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Atribuição não informada");
        }
        String normalized = value.trim().toLowerCase();
        for (MemberRole role : values()) {
            if (role.externalValue.equalsIgnoreCase(normalized)
                    || role.name().equalsIgnoreCase(normalized)) {
                return role;
            }
        }
        if ("funcionário".equalsIgnoreCase(normalized) || "funcionario".equalsIgnoreCase(normalized)) {
            return FUNCIONARIO;
        }
        if ("gerente".equalsIgnoreCase(normalized)) {
            return GERENTE;
        }
        throw new IllegalArgumentException("Atribuição inválida: " + value);
    }
}
