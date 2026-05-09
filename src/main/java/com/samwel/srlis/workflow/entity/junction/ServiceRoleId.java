package com.samwel.srlis.workflow.entity.junction;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceRoleId implements Serializable {
    @Column(name = "service_id")
    private Long serviceId;

    @Column(name = "role_id")
    private Long roleId;
}
