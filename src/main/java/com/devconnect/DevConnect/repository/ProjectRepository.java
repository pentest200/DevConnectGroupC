package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Skill search: Project.skills is an element collection of Strings (table project_skills),
     * so "s" in the join is the skill text itself. Case-insensitive exact match.
     * DISTINCT avoids duplicate projects when a project matches through several rows.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.skills s " +
            "WHERE LOWER(s) = LOWER(:skill) ORDER BY p.projectId")
    List<Project> searchBySkill(@Param("skill") String skill);

    /**
     * Projects of a developer: the projects the developer OWNS (Project.projectOwner)
     * plus the projects the developer has JOINED (Project.members -> ProjectMember.developer).
     * LEFT JOIN keeps projects that have no members; DISTINCT removes duplicates.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.projectOwner.id = :developerId OR m.developer.id = :developerId " +
            "ORDER BY p.projectId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
