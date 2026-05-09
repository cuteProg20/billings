package com.samwel.srlis.workflow.mapper;


import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.finance.mapper.InvoiceMapper;
import com.samwel.srlis.workflow.dto.ApplicationDTO;
import com.samwel.srlis.workflow.entity.Application;
import org.mapstruct.*;


@Mapper(config = MapStructConfig.class, uses = {InvoiceMapper.class, AttachmentMapper.class})
public interface ApplicationMapper {

    @Mapping(source = "creatorUser.userId",    target = "creatorUserId")
    @Mapping(source = "creatorUser.fullNames", target = "creatorUserName",
            qualifiedByName = "buildCreatorName")
    @Mapping(source = "service.serviceId",     target = "serviceId")
    @Mapping(source = "service.name",          target = "serviceName")
    @Mapping(source = "invoices",              target = "invoices")
    @Mapping(source = "attachments",           target = "attachments")
    ApplicationDTO toDTO(Application application);

    @Mapping(target = "creatorUser",          ignore = true)
    @Mapping(target = "service",              ignore = true)
    @Mapping(target = "invoices",             ignore = true)
    @Mapping(target = "payments",             ignore = true)
    @Mapping(target = "attachments",          ignore = true)
    @Mapping(target = "applicationNotes",     ignore = true)
    @Mapping(target = "panelAssessments",     ignore = true)
    @Mapping(target = "applicationApprovals", ignore = true)
    @Mapping(target = "generatedLicense",     ignore = true)
    @Mapping(target = "generatedCertificate", ignore = true)
    @Mapping(target = "projects",             ignore = true)
    // @Transient fields — populated by service layer only, never written from DTO input
    @Mapping(target = "supervisorName",       ignore = true)
    @Mapping(target = "supervisorPhone",      ignore = true)
    @Mapping(target = "scheme",               ignore = true)
    @Mapping(target = "value",                ignore = true)
    @Mapping(target = "schemeNumber",         ignore = true)
    @Mapping(target = "streetId",             ignore = true)
    @Mapping(target = "streetName",           ignore = true)
    Application toEntity(ApplicationDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "creatorUser",          ignore = true)
    @Mapping(target = "service",              ignore = true)
    @Mapping(target = "invoices",             ignore = true)
    @Mapping(target = "payments",             ignore = true)
    @Mapping(target = "attachments",          ignore = true)
    @Mapping(target = "applicationNotes",     ignore = true)
    @Mapping(target = "panelAssessments",     ignore = true)
    @Mapping(target = "applicationApprovals", ignore = true)
    @Mapping(target = "generatedLicense",     ignore = true)
    @Mapping(target = "generatedCertificate", ignore = true)
    @Mapping(target = "projects",             ignore = true)
    // @Transient fields — populated by service layer only, never written from DTO input
    @Mapping(target = "supervisorName",       ignore = true)
    @Mapping(target = "supervisorPhone",      ignore = true)
    @Mapping(target = "scheme",               ignore = true)
    @Mapping(target = "value",                ignore = true)
    @Mapping(target = "schemeNumber",         ignore = true)
    @Mapping(target = "streetId",             ignore = true)
    @Mapping(target = "streetName",           ignore = true)
    void updateFromDTO(ApplicationDTO dto, @MappingTarget Application application);

    @Named("buildCreatorName")
    default String buildCreatorName(String firstName) { return null; } // set at service level

    @AfterMapping
    default void applyDTODefaults(@MappingTarget ApplicationDTO dto) {
        if (dto.getStatus() == null) {
            dto.setStatus(Application.ApplicationStatus.SUBMITTED);
        }
        if (dto.getPaymentStatus() == null) {
            dto.setPaymentStatus(Application.PaymentStatus.PENDING);
        }
    }
}