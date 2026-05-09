package com.samwel.srlis.compliance.service;

import com.samwel.srlis.compliance.dto.CPDProgressDto;
import com.samwel.srlis.compliance.dto.CPDRecordDto;
import com.samwel.srlis.compliance.entity.workflow.CPDRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;


public interface CPDService {

    /** CM-02: Surveyor submits a new CPD activity. */
    CPDRecordDto submit(CPDRecordDto dto, Long submittedByUserId);

    /** CM-02: Staff approves or rejects a pending submission. */
    CPDRecordDto review(Long recordId, CPDRecord.ApprovalStatus decision, Long reviewerUserId);

    /** CM-01: Annual progress ring data for a surveyor. */
    CPDProgressDto getProgress(Long surveyorId, int year);

    /** CM-01 / CM-02: Find a single record by ID. */
    CPDRecordDto findById(Long id);

    /** CM-02: Paginated submission history for a surveyor. */
    Page<CPDRecordDto> listBySurveyor(Long surveyorId, Pageable pageable);

    /** Staff: all pending submissions awaiting review. */
    Page<CPDRecordDto> listPending(Pageable pageable);

    /** CM-03: Run compliance check; returns non-compliant surveyor IDs. */
    List<Long> runComplianceCheck(int year);
}
