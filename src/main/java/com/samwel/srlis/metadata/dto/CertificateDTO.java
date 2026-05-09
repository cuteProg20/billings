package com.samwel.srlis.metadata.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertificateDTO {

    private Long certificateId;
    private String certificateNumber;
    private LocalDateTime issueDate;
    private LocalDateTime expiryDate;
    private String status;
    private String statusDisplayName;

    private Long applicationId;
    private String applicationNumber;


    private String userFullName;

    private String surveyorRegistrationNumber;
    private String applicantName;
    private String applicationServiceName;
    private Long surveyorId;

    // Helper methods for Thymeleaf / frontend
    public boolean isActive() {
        return "ACTIVE".equals(status);
    }

    public boolean isExpired() {
        return "EXPIRED".equals(status) ||
                (expiryDate != null && expiryDate.isBefore(LocalDateTime.now()));
    }
}