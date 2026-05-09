    package com.samwel.srlis.actor.entity;

    import com.samwel.srlis.core.entity.AuditableEntity;
    import com.samwel.srlis.metadata.entity.Region;
    import com.samwel.srlis.metadata.entity.Street;
    import jakarta.persistence.*;
    import lombok.*;
    import lombok.experimental.SuperBuilder;

    @Entity
    @Table(name = "firms")
    @Getter
    @Setter
    @SuperBuilder
    @NoArgsConstructor
    @AllArgsConstructor
    public class Firm extends AuditableEntity {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long firmId;

        // Firm fields
        private String firmName;
        private String tin;
        private String businessLicense;
        private String brela;
        private String phone;
        private String email;

        private String plotNumber;
        private String postalAddress;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "street_id")
        private Street street;
    }