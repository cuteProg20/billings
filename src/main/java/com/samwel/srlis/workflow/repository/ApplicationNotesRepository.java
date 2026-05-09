package com.samwel.srlis.workflow.repository;

import com.samwel.srlis.workflow.entity.junction.ApplicationNotes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationNotesRepository extends JpaRepository<ApplicationNotes, Long> {

    List<ApplicationNotes> findByApplication_ApplicationId(Long applicationId);
    void deleteByApplication_ApplicationId(Long applicationId);
}

