package com.samwel.srlis.metadata.repository;

import com.samwel.srlis.metadata.entity.Institution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InstitutionRepository extends JpaRepository<Institution, Long> {

    // Pagination and searching
    Page<Institution> findByNameContainingIgnoreCaseOrTinContainingIgnoreCase(String nameKeyword, String tinKeyword, Pageable pageable);

    // Find all institutions belonging to a specific council (parent FK)
    List<Institution> findByStreetStreetId(Long steerId);

    boolean existsByName(String name);
    Optional<Institution> findByTin(String tin);
}