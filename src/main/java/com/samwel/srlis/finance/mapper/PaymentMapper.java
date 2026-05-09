package com.samwel.srlis.finance.mapper;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.finance.dto.PaymentDTO;
import com.samwel.srlis.finance.entity.Payment;
import org.mapstruct.*;

import java.util.List;

@Mapper(config = MapStructConfig.class)
public interface PaymentMapper {

    // ── Entity → DTO ──────────────────────────────────────────────────────────

    @Mapping(source = "application.applicationId",     target = "applicationId")
    @Mapping(source = "application.applicationNumber", target = "applicationNumber")
    @Mapping(source = "invoice.invoiceId",             target = "invoiceId")
    @Mapping(source = "invoice.invoiceNumber",         target = "invoiceNumber")
    PaymentDTO toDTO(Payment payment);

    List<PaymentDTO> toDTOList(List<Payment> payments);

    // ── DTO → Entity ──────────────────────────────────────────────────────────

    @Mapping(target = "paymentId",   ignore = true)
    @Mapping(target = "application", ignore = true)
    @Mapping(target = "invoice",     ignore = true)
    @Mapping(target = "createdAt",   ignore = true)
    @Mapping(target = "updatedAt",   ignore = true)
    @Mapping(target = "deletedAt",   ignore = true)
    Payment toEntity(PaymentDTO dto);

    // ── Partial update (PATCH) ────────────────────────────────────────────────

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "paymentId",   ignore = true)
    @Mapping(target = "application", ignore = true)
    @Mapping(target = "invoice",     ignore = true)
    @Mapping(target = "createdAt",   ignore = true)
    @Mapping(target = "updatedAt",   ignore = true)
    @Mapping(target = "deletedAt",   ignore = true)
    void updateFromDTO(PaymentDTO dto, @MappingTarget Payment payment);
}