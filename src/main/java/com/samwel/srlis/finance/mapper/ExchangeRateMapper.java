package com.samwel.srlis.finance.mapper;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.finance.dto.ExchangeRateDTO;
import com.samwel.srlis.finance.entity.ExchangeRate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.
        class)
public interface ExchangeRateMapper {

    ExchangeRateDTO toDto(ExchangeRate exchangeRate);

    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    ExchangeRate toEntity(ExchangeRateDTO dto);
}
