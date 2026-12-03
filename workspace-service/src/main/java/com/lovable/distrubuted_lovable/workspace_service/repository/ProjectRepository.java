package com.lovable.distrubuted_lovable.workspace_service.repository;


import com.lovable.distrubuted_lovable.common_lib.enums.ProjectRole;
import com.lovable.distrubuted_lovable.workspace_service.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project,Long> {

    @Query("""
    SELECT pm.project AS project, pm.projectRole AS role
    FROM ProjectMember pm
    WHERE pm.project.deletedAt IS NULL
      AND pm.id.userId = :userId
    ORDER BY pm.project.updatedAt DESC
    """)
    List<ProjectWithRole> findAllAccessibleByUser(@Param("userId") Long userId);

    @Query("SELECT p from Project p JOIN ProjectMember pm ON pm.project = p WHERE  p.id = :projectId AND p.deletedAt IS NULL AND pm.id.userId =:userId")
    Optional<Project> findAccessibleProjectById(@Param("projectId")Long projectId,@Param("userId")Long userId);

    @Query("SELECT p AS project, pm.projectRole AS role FROM Project p JOIN ProjectMember pm ON pm.project = p WHERE  p.id = :projectId AND p.deletedAt IS NULL AND pm.id.userId =:userId")
    Optional<ProjectWithRole> findAccessibleProjectByIdWithRole(@Param("projectId")Long projectId,@Param("userId")Long userId);

    interface  ProjectWithRole{
        Project getProject();
        ProjectRole getRole();
    }
}
