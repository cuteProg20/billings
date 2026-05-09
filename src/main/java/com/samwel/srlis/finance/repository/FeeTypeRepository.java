package com.samwel.srlis.finance.repository;

import com.samwel.srlis.finance.dto.FeeTypeDTO;
import com.samwel.srlis.finance.entity.FeeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeeTypeRepository extends JpaRepository<FeeType, String> { // PK is String (gfsCode)
    Page<FeeType> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // FIX 2: Change f.description to f.name
    @Query("SELECT new com.samwel.srlis.finance.dto.FeeTypeDTO(f.gfsCode, f.name) " +
            "FROM FeeType f ORDER BY f.name") // Ordering by name as well
    List<FeeTypeDTO> findAllForDropdown();
}

