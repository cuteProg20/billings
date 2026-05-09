package com.samwel.srlis.finance.repository;

import com.samwel.srlis.finance.entity.ProjectFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface ProjectFeeRepository extends JpaRepository<ProjectFee, Long>,
        JpaSpecificationExecutor<ProjectFee> {

    @Query("SELECT p FROM ProjectFee p WHERE p.minAmount <= :value AND p.maxAmount > :value AND p.status = :status")
    Optional<ProjectFee> findByValueAndStatus(
            @Param("value") BigDecimal value,
            @Param("status") ProjectFee.Status status
    );
}