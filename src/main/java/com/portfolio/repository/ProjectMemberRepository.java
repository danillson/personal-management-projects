package com.portfolio.repository;

import com.portfolio.domain.model.ProjectMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    long countByProjectId(Long projectId);

    boolean existsByProjectIdAndMemberId(Long projectId, Long memberId);

    java.util.Optional<ProjectMember> findByProjectIdAndMemberId(Long projectId, Long memberId);

    @Query("""
            SELECT COUNT(DISTINCT pm.project.id)
            FROM ProjectMember pm
            WHERE pm.member.id = :memberId
              AND pm.project.status NOT IN (
                  com.portfolio.domain.enums.ProjectStatus.ENCERRADO,
                  com.portfolio.domain.enums.ProjectStatus.CANCELADO
              )
            """)
    long countActiveProjectsByMemberId(@Param("memberId") Long memberId);

    @Query("SELECT COUNT(DISTINCT pm.member.id) FROM ProjectMember pm")
    long countDistinctAllocatedMembers();
}
