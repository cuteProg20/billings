package com.samwel.srlis.actor.repository;

import com.samwel.srlis.actor.entity.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long> {

    // Method for searching by name, case-insensitive, used in pagination
    Page<Resource> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Resource findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    boolean existsByName(String name);

    Optional<Resource> findByName(String name);
}