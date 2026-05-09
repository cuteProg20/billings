package com.samwel.srlis.metadata.dto;

import com.samwel.srlis.actor.entity.Surveyor;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LicenseDTO {

    private Long licenseId;
    private String licenseNumber;
    private LocalDateTime issueDate;
    private LocalDateTime expiryDate;
    private String status;
    private String statusDisplayName;

    private Long userId;
    private String userFullName;

    private Long applicationId;
    private String applicationNumber;
    private String surveyorRegistrationNumber;
    private String applicantName;
    private String applicationServiceName;

    private String revocationReason;
    private Integer renewalCount;
    private LocalDateTime boardApprovalDate;

    private Long numberSequenceId;
    private Surveyor surveyor;

    // Helper methods for Thymeleaf
    public boolean isActive() {
        return "ACTIVE".equals(status);
    }

    public boolean isExpired() {
        return "EXPIRED".equals(status) ||
                (expiryDate != null && expiryDate.isBefore(LocalDateTime.now()));
    }
}