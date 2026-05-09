package com.samwel.srlis.actor.dto;

import com.samwel.srlis.actor.entity.User.UserType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private Long userId;

    // Identity
    private String nin;
    private String checkNumber;

    // Name
    @NotBlank(message = "First name is required")
    private String firstName;
    private String middleName;
    @NotBlank(message = "Last name is required")
    private String lastName;

    // Personal details
    @NotBlank(message = "Gender is required")
    private String gender;
    private String country;

    // Contact
    @NotBlank @Email(message = "Valid email is required")
    private String email;
    @NotBlank @Email
    private String communicationEmail;
    private String phone;

    // Work details
    private String regNumber;
    private String designation;
    private String office;
    private String category;

    // Account
    private String accountStatus;
    @NotNull
    private UserType userType;

    // Roles & permissions
    private List<String> roleNames;
    private int roleCount;
    private List<String> permissionNames;

    // Stats
    private int applicationCount;

    // Audit
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Computed
    public String getFullName() {
        return String.join(" ",
                firstName  != null ? firstName  : "",
                middleName != null ? middleName : "",
                lastName   != null ? lastName   : "").trim().replaceAll("\\s+", " ");
    }

    // Add this constructor to UserDTO.java
    public UserDTO(Long userId, String firstName, String lastName) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
    }
}