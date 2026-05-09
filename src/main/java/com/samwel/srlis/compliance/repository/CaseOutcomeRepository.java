package com.samwel.srlis.compliance.repository;

import com.samwel.srlis.compliance.entity.CaseOutcome;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CaseOutcomeRepository extends JpaRepository<CaseOutcome, Long> {

    Optional<CaseOutcome> findByDisciplinaryCase_DisciplinaryCaseId(Long caseId);

    boolean existsByDisciplinaryCase_DisciplinaryCaseId(Long caseId);
}
