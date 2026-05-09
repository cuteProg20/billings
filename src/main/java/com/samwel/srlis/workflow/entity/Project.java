package com.samwel.srlis.workflow.entity;

import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.metadata.entity.Street;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@Table(name = "projects")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Project extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "project_id")
    private Long projectId;

    @Column(nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "scheme_type", nullable = false, length = 100)
    private SchemeType scheme;

    @Column(name = "scheme_number", nullable = false, length = 100)
    private String schemeNumber;

    @Column(name = "project_value", precision = 18, scale = 2, nullable = false)
    private BigDecimal value;

    @Column(name = "supervisor_name", nullable = false, length = 150)
    private String supervisorName;

    @Column(name = "supervisor_phone", nullable = true, length = 20)
    private String supervisorPhone;

    // File storage paths (recommended over storing blobs in DB)
    @Column(name = "contract_file_path", length = 500)
    private String contractFilePath;

    @Column(name = "affidavit_file_path", length = 500)
    private String affidavitFilePath;

    @Column(name = "contract_file_name", length = 50)
    private String contractFileName;

    @Column(name = "affidavit_file_name", length = 50)
    private String affidavitFileName;

    // Optional: business helper methods
    @Transient
    public boolean isHighValue() {
        return value != null && value.compareTo(new BigDecimal("1000000000000000")) >= 0;
    }

    public enum SchemeType {

        DETAILED_PLANNING_SCHEME("Detailed Planning Scheme"),
        GENERAL_SCHEME("General Scheme");

        private final String displayName;

        SchemeType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        // Optional: if you want the enum name in lowercase / snake_case in DB/JSON
        public String getCode() {
            return name();  // or name().toLowerCase()
        }
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "street_id")
    @EqualsAndHashCode.Exclude
    private Street street;


    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "application_id")
    @ToString.Exclude
    private Application application;

}
