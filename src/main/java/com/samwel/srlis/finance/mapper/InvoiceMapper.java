package com.samwel.srlis.finance.mapper;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.finance.dto.InvoiceDTO;
import com.samwel.srlis.finance.entity.Invoice;
import com.samwel.srlis.workflow.mapper.AttachmentMapper;
import org.mapstruct.*;
import java.util.List;


@Mapper(config = MapStructConfig.class, uses = {PaymentMapper.class, AttachmentMapper.class})
public interface InvoiceMapper {

    // ── Entity → DTO ──────────────────────────────────────────────────────────

    @Mapping(source = "application.applicationId",       target = "applicationId")
    @Mapping(source = "application.applicationNumber",   target = "applicationNumber")
    @Mapping(source = "application.service.name",        target = "serviceName")
    @Mapping(source = "application.service.process.name",target = "processName")
    @Mapping(source = "payments",                        target = "payments")
    @Mapping(source = "paymentProofs",                   target = "paymentProofs")
    InvoiceDTO toDTO(Invoice invoice);

    List<InvoiceDTO> toDTOList(List<Invoice> invoices);

    // ── DTO → Entity ──────────────────────────────────────────────────────────

    @Mapping(target = "invoiceId",     ignore = true)
    @Mapping(target = "application",   ignore = true)
    @Mapping(target = "payments",      ignore = true)
    @Mapping(target = "paymentProofs", ignore = true)
    @Mapping(target = "createdAt",     ignore = true)
    @Mapping(target = "updatedAt",     ignore = true)
    @Mapping(target = "deletedAt",     ignore = true)
    Invoice toEntity(InvoiceDTO dto);

    // ── Partial update (PATCH) ────────────────────────────────────────────────

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "invoiceId",     ignore = true)
    @Mapping(target = "application",   ignore = true)
    @Mapping(target = "payments",      ignore = true)
    @Mapping(target = "paymentProofs", ignore = true)
    @Mapping(target = "createdAt",     ignore = true)
    @Mapping(target = "updatedAt",     ignore = true)
    @Mapping(target = "deletedAt",     ignore = true)
    void updateFromDTO(InvoiceDTO dto, @MappingTarget Invoice invoice);
}