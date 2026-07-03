package com.portfolio.repository;

import com.portfolio.domain.enums.ProjectStatus;
import com.portfolio.domain.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long>, JpaSpecificationExecutor<Project> {

    @Query("""
            SELECT p.status AS status, COUNT(p) AS quantity
            FROM Project p
            GROUP BY p.status
            """)
    List<StatusCountProjection> countProjectsByStatus();

    @Query("""
            SELECT p.status AS status, COALESCE(SUM(p.totalBudget), 0) AS totalBudget
            FROM Project p
            GROUP BY p.status
            """)
    List<StatusBudgetProjection> sumBudgetByStatus();

    List<Project> findByStatusAndActualEndDateIsNotNull(ProjectStatus status);

    interface StatusCountProjection {
        ProjectStatus getStatus();

        Long getQuantity();
    }

    interface StatusBudgetProjection {
        ProjectStatus getStatus();

        BigDecimal getTotalBudget();
    }
}
