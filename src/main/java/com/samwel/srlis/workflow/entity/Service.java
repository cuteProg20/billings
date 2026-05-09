package com.samwel.srlis.workflow.entity;

import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.finance.entity.FeeStructure;
import com.samwel.srlis.metadata.entity.Catalogue;
import com.samwel.srlis.workflow.entity.junction.ServiceRole;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Entity
@Table(name = "service")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
public class Service extends AuditableEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "service_id")
    private Long serviceId;

    private String name;

    private String description;

    private String status;

    public boolean getStatus() {
        if (status == null) {
            return false;
        }
        return status.equalsIgnoreCase("active");
    }

    // FOREIGN KEYS (1:M relationships where Service is the 'Many' side)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fee_structure_id")
    @ToString.Exclude
    private FeeStructure feeStructure;

    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "catalogue_code")
    @ToString.Exclude
    private Catalogue catalogue;

    private BigDecimal baseFee;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "process_id")
    @ToString.Exclude
    private com.samwel.srlis.workflow.entity.Process process; // FK to PROCESS

    //M:M Relationship (via SERVICE_ROLE)
    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<ServiceRole> serviceRoles = new HashSet<>();;

    @OneToMany(mappedBy = "service",  fetch = FetchType.LAZY)
    @Builder.Default
    @ToString.Exclude
    private Set<Application> applications =  new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "service_role", joinColumns = @JoinColumn(name = "service_id"))
    @Column(name = "role_id")
    @Builder.Default
    private List<Long> roleIds = new ArrayList<>();

    public enum Status {
        ACTIVE("Active"),
        INACTIVE("Inactive");
        private final String displayName;
        Status(String displayName) {
            this.displayName = displayName;
        }
        public String getDisplayName() {
            return displayName;
        }

    }

    // Helper to get first stage
    public ApprovalStage getFirstApprovalStage() {
        return process.getFirstStage();
    }

    public String getFirstStageName() {
        return getFirstApprovalStage().getStageName();
    }
}
