package com.samwel.srlis.metadata.entity;

import com.samwel.srlis.actor.entity.Surveyor;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "offices")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Office {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long officeId;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "business_license", length = 100)
    private String code;

    @Column(length = 50)
    private String status;

    private String streetName;

    private String wardName;

    // Owning side is Surveyor → this is the inverse side
    @OneToMany(mappedBy = "office", fetch = FetchType.LAZY)
    @Builder.Default
    @ToString.Exclude
    private Set<Surveyor> surveyors = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institution_id")
    @ToString.Exclude
    private Institution institution;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "street_id")
    @ToString.Exclude
    private Street street;
}