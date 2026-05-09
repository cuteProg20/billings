package com.samwel.srlis.actor.dto;

import com.samwel.srlis.actor.entity.Surveyor.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyorDTO {

    private Long surveyorId;
    private String registrationNumber;

    // === Core Selection ===
    @NotNull(message = "Entity type is required")
    private EntityType entityType;

    @NotNull(message = "Category is required")
    private Category category;

    @NotNull(message = "Nationality is required")
    private Nationality nationality;

    // === Common Contact ===
    @NotBlank(message = "TIN is required")
    private String tin;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9+\\-\\s]+$", message = "Invalid phone format")
    private String phone;

    @NotBlank(message = "Email is required")
    @Email(message = "Valid email is required")
    private String email;

    // === Individual — Identity ===
    private String nin;
    private String firstName;
    private String middleName;
    private String lastName;
    private String passportNumber;
    private String countryOfOrigin;

    // === Individual — Professional ===
    private PlannerType      plannerType;
    private EmploymentStatus employmentStatus;
    private String           employerName;
    private String           employerStreet;
    private LocalDateTime    yearOfGraduation;
    private String           university;
    private String           courseName;
    private AcademicCredentials academicCredentials;

    // === Firm ===
    private String firmName;
    private String businessLicense;
    private String brela;
    private String plotNumber;
    private String postalAddress;
    private String licenseNumber;
    private String address;

    // === Status ===
    private SurveyorStatus status;
    private LocalDate      fullRegistrationDate;
    private LocalDate      graduateRegistrationDate;
    private String         suspensionNote;

    // === User Link ===
    private Long   userId;
    private String userFullName;

    // === Computed ===
    public String getFullName() {
        if (entityType == EntityType.FIRM) return firmName;
        return String.join(" ",
                firstName  != null ? firstName  : "",
                middleName != null ? middleName : "",
                lastName   != null ? lastName   : "").trim().replaceAll("\\s+", " ");
    }
}