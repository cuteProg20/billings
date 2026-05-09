package com.samwel.srlis.metadata.repository;

import com.samwel.srlis.metadata.entity.Council;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CouncilRepository extends JpaRepository<Council, Long> {

    Page<Council> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(String nameKeyword, String codeKeyword, Pageable pageable);

    // Find all councils belonging to a specific district (parent FK)
    List<Council> findByDistrictDistrictId(Long districtId);

    boolean existsByName(String name);
    Optional<Council> findByCode(String code);
}