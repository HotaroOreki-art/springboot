package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // string skills on the project, or a Skill row on the tech stack. DISTINCT so a project is returned once.
    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN p.skills skillName
            LEFT JOIN p.techStack tech
            WHERE LOWER(skillName) = LOWER(:skill)
               OR LOWER(tech.name) = LOWER(:skill)
            """)
    List<Project> findBySkill(@Param("skill") String skill);

    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN p.members member
            WHERE p.projectOwner.id = :developerId
               OR member.developer.id = :developerId
            """)
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}
