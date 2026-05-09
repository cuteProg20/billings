package com.samwel.srlis.workflow.dto.junction;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@ToString
@EqualsAndHashCode
public class ApplicationNotesDTO {

    private Long applicationNotesId;

    private String comments;
    private String action;

    private Long applicationId;

}
