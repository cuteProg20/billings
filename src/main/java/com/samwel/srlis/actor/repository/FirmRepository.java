package com.samwel.srlis.actor.repository;

import com.samwel.srlis.actor.entity.Firm;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FirmRepository extends JpaRepository<Firm, Long> {

    Page<Firm> findByFirmNameContainingIgnoreCaseOrTinContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String firmNameKeyword,
            String tinKeyword,
            String emailKeyword,
            Pageable pageable);
}