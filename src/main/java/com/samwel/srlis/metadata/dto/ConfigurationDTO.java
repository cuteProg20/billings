package com.samwel.srlis.metadata.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfigurationDTO {
    private String name;
    private String value;
    private LocalDateTime createdAt;
}
