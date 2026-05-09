package com.samwel.srlis.workflow.repository;

import com.samwel.srlis.workflow.dto.ApplicationDTO;
import com.samwel.srlis.workflow.entity.Application;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    /**
     * Finds Applications by matching a term in its type ID, status, or the
     * creator's NIN.
     */
    Optional<Application> findByApplicationNumber(String applicationNumber);
    Page<Application> findByApplicationTypeIdContainingIgnoreCaseOrStatusContainingIgnoreCaseOrCreatorUser_Nin(String applicationTypeId, String status, String creatorUserNin, Pageable pageable);
    Page<Application> findByCreatorUser_UserId(Long creatorUserId, Pageable pageable);
    @EntityGraph(attributePaths = {"user", "user.userRoles", "user.userRoles.role"})
    Page<Application> findAll(Specification<Application> spec, Pageable pageable);
    Page<Application> findByStatus(Application.ApplicationStatus status, Pageable pageable);
    Page<Application> findByStatusAndPaymentStatus(Application.ApplicationStatus status, Application.PaymentStatus paymentStatus, Pageable pageable);
    @Query("""
        SELECT a FROM Application a
        WHERE a.status = 'SUBMITTED'
          AND a.paymentStatus IN ('PAID', 'WAIVED')
        ORDER BY a.submittedAt ASC
        """)
    List<Application> findPaidAndAwaitingReview();

    // Dashboard counters
    long countByStatus(Application.ApplicationStatus status);
    long countByCreatorUser_UserIdAndStatus(Long userId, Application.ApplicationStatus status);

    @Query(value = "SELECT nextval('application_number_seq')", nativeQuery = true)
    Long nextApplicationSequence();
}
