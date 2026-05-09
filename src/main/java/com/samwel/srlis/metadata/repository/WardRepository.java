package com.samwel.srlis.metadata.repository;

import com.samwel.srlis.metadata.entity.Ward;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WardRepository extends JpaRepository<Ward, Long> {

    List<Ward> findByCouncilCouncilIdOrderByNameAsc(Long wardId);
    Page<Ward> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(
            String nameKeyword,
            String codeKeyword,
            Pageable pageable);

    List<Ward> findByCouncil_CouncilId(Long councilId);
}