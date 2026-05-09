package com.samwel.srlis.finance.service.impl;


import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.finance.dto.ExchangeRateDTO;
import com.samwel.srlis.finance.entity.ExchangeRate;
import com.samwel.srlis.finance.mapper.ExchangeRateMapper;
import com.samwel.srlis.finance.repository.ExchangeRateRepository;
import com.samwel.srlis.finance.service.ExchangeRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateServiceImpl implements ExchangeRateService {

    private final ExchangeRateRepository exchangeRateRepository;
    private final ExchangeRateMapper exchangeRateMapper;

    private static final String RESOURCE_NAME = "Exchange Rate";

    @Override
    public ExchangeRateDTO save(ExchangeRateDTO exchangeRateDTO) {
        log.info("Saving exchange rate: {}", exchangeRateDTO.getRate());
        ExchangeRate entity = exchangeRateMapper.toEntity(exchangeRateDTO);

        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());

        ExchangeRate savedEntity = exchangeRateRepository.save(entity);
        return exchangeRateMapper.toDto(savedEntity);
    }

    @Override
    public ExchangeRateDTO getById(Long rateId) {
        ExchangeRate entity = exchangeRateRepository.findById(rateId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "ID", rateId));
        return exchangeRateMapper.toDto(entity);
    }

    @Override
    public List<ExchangeRateDTO> getAll() {
        return exchangeRateRepository.findAll().stream()
                .map(exchangeRateMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Long rateId) {
        if (!exchangeRateRepository.existsById(rateId)) {
            throw new ResourceNotFoundException(RESOURCE_NAME, "ID", rateId);
        }
        exchangeRateRepository.deleteById(rateId);
        log.warn("Deleted exchange rate with ID: {}", rateId);
    }

    /**
     * Returns the most current active exchange rate.
     * Throws ResourceNotFoundException if no rate is configured.
     */
    public ExchangeRate getLatestRate() {
        return exchangeRateRepository.findTopByOrderByCreatedAtDesc()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "ExchangeRate", "latest", "No exchange rate found in the system"));
    }

    /**
     * Optional: Safe version that returns Optional
     */
    public Optional<ExchangeRate> findLatestRate() {
        return exchangeRateRepository.findTopByOrderByCreatedAtDesc();
    }

    /**
     * Convenience method used during invoice creation – logs clearly
     */
    public ExchangeRate getCurrentRateForConversion() {
        ExchangeRate rate = getLatestRate();
        log.info("Using exchange rate: {} TZS/USD (effective: {})",
                rate.getRate().stripTrailingZeros().toPlainString(),
                rate.getCreatedAt() != null ? rate.getCreatedAt() : rate.getCreatedAt());
        return rate;
    }

    @Override
    @Cacheable(value = "exchangeRateCache", key = "'currentRate'")
    public BigDecimal getCurrentRate() {
        log.info("Querying database for the latest exchange rate...");

        return exchangeRateRepository.findFirstByOrderByCreatedAtDesc()
                .map(ExchangeRate::getRate)
                .filter(rate -> rate.compareTo(BigDecimal.ZERO) > 0)
                .orElseThrow(() -> new IllegalStateException(
                        "Exchange rate not found or invalid. Please ensure rates are configured in the finance module."
                ));
    }
}