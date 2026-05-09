package com.samwel.srlis.metadata.repository;

import com.samwel.srlis.metadata.entity.Street;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StreetRepository extends JpaRepository<Street, Long> {

    List<Street> findByWardWardIdOrderByNameAsc(Long wardId);
    Page<Street> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(
            String nameKeyword,
            String codeKeyword,
            Pageable pageable);

    List<Street> findByWard_WardId(Long wardId);
}