package com.samwel.srlis.finance.repository;

import com.samwel.srlis.finance.entity.Offering;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OfferingRepository extends JpaRepository<Offering, Long> {
    List<Offering> findByNameContainingIgnoreCase(String name);
}