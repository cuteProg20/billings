package com.samwel.srlis.metadata.entity;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.core.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "number_sequence")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class NumberSequence extends AuditableEntity {


    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sequence_id")
    private Long sequenceId;

    @Enumerated(EnumType.STRING)
    private NumberSequence.SequenceType sequenceType;

    @Enumerated(EnumType.STRING)
    private NumberSequence.Category category;

    private String prefix;
    private String initialNumber;
    private String currentNumber;

    @OneToOne(mappedBy = "numberSequence", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private License license;

    @Getter
    public enum SequenceType {
        FULLY_REGISTERED("Fully Registered"),
        CONSULTING("Consulting"),
        TECHNICIAN("Technician"),
        GRADUATE("Graduate"),
        STUDENT("Student"),
        SURVEYOR_FIRM("Surveyor Firm");

        private final String label;
        SequenceType(String label) { this.label = label; }
    }

    @Getter
    public enum Category {
        FOREIGN_FIRM("Foreign Firm"),
        FOREIGN_MEMBER("Foreign Member"),
        LOCAL_FIRM("Local Firm"),
        LOCAL_MEMBER("Local Member"),
        PROJECT("Project");

        private final String label;

        Category(String label) { this.label = label; }

        public String getLabel() { return label; }

        public static Category fromLabel(String label) {
            for (Category category : values()) {
                if (category.label.equalsIgnoreCase(label)) {
                    return category;
                }
            }
            throw new IllegalArgumentException("Unknown category label: " + label);
        }

        public static Category fromString(String value) {
            try {
                return valueOf(value.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Unknown category: " + value);
            }
        }
    }
}
