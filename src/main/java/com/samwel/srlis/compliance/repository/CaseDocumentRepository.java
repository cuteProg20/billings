package com.samwel.srlis.compliance.repository;

import com.samwel.srlis.compliance.entity.workflow.CaseDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CaseDocumentRepository extends JpaRepository<CaseDocument, Long> {

    List<CaseDocument> findByDisciplinaryCase_DisciplinaryCaseId(Long caseId);

    boolean existsByDisciplinaryCase_DisciplinaryCaseIdAndChecksum(Long caseId, String checksum);
}
