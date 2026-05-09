package com.samwel.srlis.metadata.repository;

import com.samwel.srlis.metadata.entity.Office;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OfficeRepository extends JpaRepository<Office, Long> {

    Page<Office> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(String nameKeyword, String codeKeyword, Pageable pageable);

    List<Office> findByInstitutionInstitutionId(Long institutionId);

    boolean existsByName(String name);
    Optional<Office> findByCode(String code);
}