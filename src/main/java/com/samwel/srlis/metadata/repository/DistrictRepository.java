package com.samwel.srlis.metadata.repository;

import com.samwel.srlis.metadata.entity.District;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DistrictRepository extends JpaRepository<District, Long>, JpaSpecificationExecutor<District> {

    Page<District> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(String nameKeyword, String codeKeyword, Pageable pageable);
    List<District> findByRegionRegionId(Long regionId);
    boolean existsByName(String name);
    Optional<District> findByCode(String code);
    List<District> findAll();
    Page<District> findAll(Specification<District> spec, Pageable pageable);



    @Query("""
            SELECT d FROM District d
            LEFT JOIN d.region r
            WHERE (:search IS NULL OR :search = ''
                   OR LOWER(d.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(d.code) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<District> findAllWithSearch(@Param("search") String search, Pageable pageable);

    @Query("""
            SELECT d FROM District d
            LEFT JOIN d.region r
            WHERE r.regionId = :regionId
              AND (:search IS NULL OR :search = ''
                   OR LOWER(d.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(d.code) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<District> findByRegionWithSearch(
            @Param("regionId") Long regionId,
            @Param("search") String search,
            Pageable pageable);
}