package com.samwel.srlis.actor.entity;


import com.samwel.srlis.actor.entity.junction.UserRole;
import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.finance.entity.Fine;
import com.samwel.srlis.workflow.entity.Application;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Entity
@Table(name = "user")
@EqualsAndHashCode(callSuper = true, exclude = {"createdApplications", "fines"})
@ToString(callSuper = true, exclude = {"createdApplications", "fines"})
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
public class User extends AuditableEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(unique = true, nullable = true)
    private String nin;

    @Column(name = "check_number", unique = true, nullable = true)
    private String checkNumber;

    @Column(name = "first_name", nullable = false)
    private String firstName;
    @Column(name = "middle_name", nullable = false)
    private String middleName;
    @Column(name = "last_name", nullable = false)
    private String lastName;
    @Column(name = "gender", nullable = false)
    private String gender;
    @Column(name = "email", unique = true, nullable = false)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "phone", unique = true, nullable = true)
    private String phone;

    @Column(name = "reg_number", unique = true, nullable = true)
    private String regNumber;

    @Column(name = "designation", nullable = true)
    private String designation;

    @Column(name = "office", nullable = true)
    private String office;

    private String accountStatus;

    @Column(name = "communication_email", unique = true, nullable = false)
    private String communicationEmail;
    private String userType;

    @Transient
    private List<String> roleNames;

    @Transient
    private String fullNames = firstName + " " + middleName + " " + lastName;

    @Transient
    private List<String> permissionNames;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<UserRole> userRoles = new HashSet<>();

    @OneToMany(mappedBy = "user")
    private Set<Fine> fines;

    @OneToMany(mappedBy = "creatorUser")
    @Builder.Default
    private Set<Application> createdApplications =  new HashSet<>();

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
    private Surveyor surveyor;

    public enum UserType {
        INTERNAL,
        EXTERNAL
    }
}