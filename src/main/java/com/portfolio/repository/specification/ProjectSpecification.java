package com.portfolio.repository.specification;

import com.portfolio.domain.enums.ProjectStatus;
import com.portfolio.domain.model.Project;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public final class ProjectSpecification {

    private ProjectSpecification() {
    }

    public static Specification<Project> withFilters(
            String name,
            ProjectStatus status,
            Long managerId,
            LocalDate startDateFrom,
            LocalDate startDateTo
    ) {
        return Specification.where(nameContains(name))
                .and(hasStatus(status))
                .and(hasManager(managerId))
                .and(startDateFrom(startDateFrom))
                .and(startDateTo(startDateTo));
    }

    private static Specification<Project> nameContains(String name) {
        return (root, query, cb) -> {
            if (name == null || name.isBlank()) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
        };
    }

    private static Specification<Project> hasStatus(ProjectStatus status) {
        return (root, query, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    private static Specification<Project> hasManager(Long managerId) {
        return (root, query, cb) -> managerId == null ? cb.conjunction() : cb.equal(root.get("manager").get("id"), managerId);
    }

    private static Specification<Project> startDateFrom(LocalDate from) {
        return (root, query, cb) -> from == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("startDate"), from);
    }

    private static Specification<Project> startDateTo(LocalDate to) {
        return (root, query, cb) -> to == null ? cb.conjunction() : cb.lessThanOrEqualTo(root.get("startDate"), to);
    }
}
