package com.samwel.srlis.actor.dto.junction;

import lombok.Data;
import java.time.OffsetDateTime;

@Data
public class SurveyorDocumentDTO {
    private Long id;
    private Long surveyorId;
    private Long documentId;
    private String fileName;
    private String status; // Mapped from SubmissionStatus Enum
    private OffsetDateTime submissionDate;
}