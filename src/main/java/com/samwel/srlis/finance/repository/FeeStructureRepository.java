package com.samwel.srlis.finance.repository;

import com.samwel.srlis.finance.entity.FeeStructure;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeeStructureRepository extends JpaRepository<FeeStructure, Long> {
    Page<FeeStructure> findByAmountTZSOrAmountUSD(Double amountTZS, Double amountUSD, Pageable pageable);

    List<FeeStructure> findByFeeType_GfsCode(String gfsCode);

}