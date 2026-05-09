package com.samwel.srlis.workflow.repository;

import com.samwel.srlis.workflow.entity.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ServiceRepository extends JpaRepository<Service, Long> {

    Page<Service> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrCatalogue_CodeContainingIgnoreCase(
            String name, String description, String catalogueCode, Pageable pageable);

    Optional<Service> findByNameContainingIgnoreCase(String name);

    @Query("SELECT s FROM Service s " +
            "LEFT JOIN FETCH s.process p " +
            "LEFT JOIN FETCH p.approvalStages st " +
            "WHERE s.serviceId = :serviceId " +
            "ORDER BY st.sequence ASC")
    Optional<Service> findByIdWithProcessAndStages(@Param("serviceId") Long serviceId);

    @Query("SELECT s FROM Service s " +
            "LEFT JOIN FETCH s.process p " +
            "WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :term1, '%')) " +
            "AND LOWER(s.name) LIKE LOWER(CONCAT('%', :term2, '%'))")
    Optional<Service> findByTwoTermsWithProcess(
            @Param("term1") String term1,
            @Param("term2") String term2
    );
}