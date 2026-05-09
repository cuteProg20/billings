package com.samwel.srlis.workflow.entity.junction;

import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.entity.Document;
import com.samwel.srlis.workflow.entity.Process;
import com.samwel.srlis.workflow.entity.Service;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "application_notes")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@ToString(callSuper = true)
public class ApplicationNotes extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "application_notes_id")
    private Long applicationNotesId;

    @Column(nullable = false, length = 200)
    private String comments;

    @Column(nullable = false, length = 50)
    private String action;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "application_id", nullable = false)
    @ToString.Exclude
    private Application application;
}
