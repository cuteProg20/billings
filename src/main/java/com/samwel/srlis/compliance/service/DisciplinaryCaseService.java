package com.samwel.srlis.compliance.service;

import com.samwel.srlis.compliance.dto.CaseDocumentDto;
import com.samwel.srlis.compliance.dto.CaseOutcomeDto;
import com.samwel.srlis.compliance.dto.DisciplinaryCaseDto;
import com.samwel.srlis.compliance.entity.workflow.DisciplinaryCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;
import java.util.UUID;

public interface DisciplinaryCaseService {

    /** CM-04: Open a new disciplinary case. */
    DisciplinaryCaseDto openCase(DisciplinaryCaseDto dto, Long createdByUserId);

    /** CM-04: Load a single case (with attachments and outcome). */
    DisciplinaryCaseDto findById(Long caseId);

    /** CM-04: Paginated list, optionally filtered by status. */
    Page<DisciplinaryCaseDto> list(DisciplinaryCase.CaseStatus status, Pageable pageable);

    /** CM-04: Transition to a new status (workflow enforced). */
    DisciplinaryCaseDto transition(Long caseId, DisciplinaryCase.CaseStatus target, String note, Long actorUserId);

    /** CM-04: Attach a supporting document. */
    CaseDocumentDto attachDocument(Long caseId, CaseDocumentDto dto, Long uploadedByUserId);

    /** CM-08: Record outcome + penalty. Triggers suspension if flagged. */
    CaseOutcomeDto recordOutcome(Long caseId, CaseOutcomeDto dto, Long actorUserId);

    /** CM-08: Get the outcome for a case. */
    CaseOutcomeDto getOutcome(Long caseId);

    /** CM-04: Status counts for the Kanban board header badges. */
    Map<DisciplinaryCase.CaseStatus, Long> statusCounts();
}
