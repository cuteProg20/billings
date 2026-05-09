package com.samwel.srlis.workflow.dto.junction;

import com.samwel.srlis.workflow.entity.junction.AssessmentOutcome;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationPanelAssessmentDto {

    private Long panelAssessmentId;

    private Long applicationId;

    private LocalDateTime assessmentDate;

    private String panelChairName;

    private Set<String> panelMembers;

    private String assessmentNotes;

    private AssessmentOutcome outcome;

    @PositiveOrZero(message = "Score must be non-negative")
    private BigDecimal score;

    private Boolean isInterview;

}