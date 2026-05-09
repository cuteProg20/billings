package com.samwel.srlis.core.entity.publicly;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "faq_items",
       indexes = @Index(name = "idx_faq_category_order", columnList = "category, displayOrder"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FaqItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String question;

    /** HTML answer — rendered with th:utext in the template. */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String answer;

    /**
     * Controls ordering within a category (TC-PA06-01).
     * Lower = shown first.
     */
    @Column(name = "display_order", nullable = false)
    private int order;

    @Column(nullable = false)
    private boolean active;
}
