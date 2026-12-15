package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findProjectsBySkill(@Param("skillName") String skill);

    @Query("SELECT p FROM Project p WHERE p.owner.developerId = :developerId")
    List<Project> findProjectsByOwnerId(@Param("developerId") Long developerId);

}
