package com.samwel.srlis.actor.entity;

import com.samwel.srlis.compliance.entity.workflow.CPDRecord;
import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.metadata.entity.Certificate;
import com.samwel.srlis.metadata.entity.License;
import com.samwel.srlis.metadata.entity.Office;
import com.samwel.srlis.metadata.entity.Street;
import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Entity
@Table(name = "surveyors",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "registration_number", name = "uk_registration_number"),
                @UniqueConstraint(columnNames = "nin", name = "uk_nin"),
                @UniqueConstraint(columnNames = "tin", name = "uk_tin"),
                @UniqueConstraint(columnNames = "business_license", name = "uk_business_license")
        },
        indexes = {
                @Index(name = "idx_entity_type", columnList = "entity_type"),
                @Index(name = "idx_category", columnList = "category"),
                @Index(name = "idx_nationality", columnList = "nationality"),
                @Index(name = "idx_registration_number", columnList = "registration_number")
        }
)
//@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
//@DiscriminatorColumn(name = "entity_type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Surveyor extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long surveyorId;

    @Column(name = "registration_number", unique = true, nullable = true, length = 50)
    private String registrationNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type", nullable = false)
    private EntityType entityType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Nationality nationality;

    // === COMMON FIELDS ===
    @Column(nullable = true)
    private String tin;

    private String phone;

    private String email;

    // === INDIVIDUAL ONLY ===
    private String nin;
    private String firstName;
    private String middleName;
    private String lastName;

    @Transient
    public String getFullName() {
        return Stream.of(firstName, middleName, lastName)
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" "));
    }


    @Column(nullable = true, length = 50)
    private String passportNumber;

    @Column(nullable = true, length = 50)
    private String countryOfOrigin;

    @Enumerated(EnumType.STRING)
    private PlannerType plannerType;

    @Enumerated(EnumType.STRING)
    private EmploymentStatus employmentStatus;

    @Column(nullable = true)
    private String employerName;

    @Column(name = "employer_street", nullable = true)
    private String employerStreet;

    @Column(name = "year_of_graduation", nullable = true)
    private LocalDateTime yearOfGraduation;

    @Column(name = "university", nullable = true, length = 50)
    private String university;

    // === FIRM ONLY ===
    @Column(nullable = true, name = "firm_name")
    private String firmName;

    @Column(nullable = true, name = "business_license")
    private String businessLicense;

    @Column(nullable = true, name = "brela")
    private String brela;

    @Column(nullable = true, name = "plot_number")
    private String plotNumber;

    @Column(nullable = true, name = "postal_address")
    private String postalAddress;

    @Column(name = "course_name")
    private String courseName;

    @Enumerated(EnumType.STRING)
    private AcademicCredentials academicCredentials;

    @Enumerated(EnumType.STRING)
    private SurveyorStatus status;  // "ACTIVE", "INACTIVE", "SUSPENDED", etc.

    public enum SurveyorStatus {
        ACTIVE("ACTIVE"),
        INACTIVE("INACTIVE"),
        SUSPENDED("SUSPENDED");

        private final String label;
        SurveyorStatus(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum AcademicCredentials {
        DIPLOMA("DIPLOMA"),
        BACHELOR("BACHELOR"),
        MASTER("MASTER"),
        PHD("PHD");

        private final String label;

        AcademicCredentials(String label) { this.label = label; }
        public String getLabel() { return label; }
    }
    @Column(name = "full_registration_date",  nullable = true)
    private LocalDate fullRegistrationDate;

    @Column(name = "graduate_registration_date",  nullable = true)
    private LocalDate graduateRegistrationDate;

    @Column(name = "suspension_note", columnDefinition = "TEXT", nullable = true)
    private String suspensionNote;

    @Transient
    private String licenseNumber;

    @OneToMany(mappedBy = "surveyor", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<License> licenses = new ArrayList<>();

    @OneToMany(mappedBy = "surveyor", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Certificate> certificates = new ArrayList<>();

    // === ADDRESS (Shared but optional per type) ===
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "street_id")
    private Street street;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "office_id")
    private Office office;

    @OneToOne(fetch = FetchType.LAZY )
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(
            mappedBy = "surveyor",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<CPDRecord> cpdRecords = new HashSet<>();

    // ========================
    // ENUMS
    // ========================

    public enum EntityType {
        INDIVIDUAL, FIRM
    }

    public enum Category {
        FULLY_REGISTERED("Fully Registered"),
        CONSULTANT("Consultant"),
        TECHNICIAN("Technician"),
        GRADUATE("Graduate"),
        STUDENT("Student"),
        FOREIGNER("Foreigner"),
        FIRM("Firm"),
        LOCAL("Local");

        private final String label;
        Category(String label) {
            this.label = label;
        }
        public String getLabel() {
            return label;
        }
        // New helper
        public boolean isIndividual() {
            return this != FIRM && this != LOCAL;
        }
        public static List<Category> getIndividualCategories() {
            return Arrays.stream(values())
                    .filter(Category::isIndividual)
                    .collect(Collectors.toList());
        }
    }

    public enum Nationality {
        LOCAL, FOREIGN
    }

    public enum PlannerType {
        CONSULTANT("Consulting Town Planner"),
        FULLY_REGISTERED("Fully Registered Town Planner"),
        TECHNICIAN("Technician Town Planner"),
        GRADUATE("Graduate Town Planner"),
        FIRM("Firm");

        private final String label;
        PlannerType(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum EmploymentStatus {
        EMPLOYED, SELF_EMPLOYED, NOT_EMPLOYED;

        public String getLabel() {
            return switch (this) {
                case EMPLOYED -> "Employed";
                case SELF_EMPLOYED -> "Self-Employed";
                case NOT_EMPLOYED -> "Not Employed";
                default -> name();
            };
        }
    }

    @AssertTrue
    public boolean isValidSurveyor() {
        if (entityType == EntityType.INDIVIDUAL) {
            return firstName != null && lastName != null;
        }
        if (entityType == EntityType.FIRM) {
            return firmName != null;
        }
        return true;
    }

}