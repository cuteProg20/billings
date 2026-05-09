package com.samwel.srlis.finance.repository;

import com.samwel.srlis.finance.entity.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {

    Optional<ExchangeRate> findTopByOrderByCreatedAtDesc();

    Optional<ExchangeRate> findFirstByOrderByCreatedAtDesc();
}