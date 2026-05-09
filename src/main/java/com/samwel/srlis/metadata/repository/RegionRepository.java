package com.samwel.srlis.metadata.repository;

import com.samwel.srlis.metadata.entity.Region;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RegionRepository extends JpaRepository<Region, Long> {

    // Search method supporting pagination
    Page<Region> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(String nameKeyword, String codeKeyword, Pageable pageable);

    boolean existsByName(String name);
    Optional<Region> findByCode(String code);
}