package com.samwel.srlis.finance.service;

import com.samwel.srlis.finance.dto.ExchangeRateDTO;

import java.math.BigDecimal;
import java.util.List;

public interface ExchangeRateService {

    ExchangeRateDTO save(ExchangeRateDTO exchangeRateDTO);

    ExchangeRateDTO getById(Long rateId);

    List<ExchangeRateDTO> getAll();

    void delete(Long rateId);

    BigDecimal getCurrentRate();
}