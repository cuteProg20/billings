package com.samwel.srlis.compliance.mapper;


import com.samwel.srlis.compliance.dto.CaseDocumentDto;
import com.samwel.srlis.compliance.dto.CaseOutcomeDto;
import com.samwel.srlis.compliance.dto.DisciplinaryCaseDto;
import com.samwel.srlis.compliance.entity.CaseOutcome;
import com.samwel.srlis.compliance.entity.workflow.CaseDocument;
import com.samwel.srlis.compliance.entity.workflow.DisciplinaryCase;
import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import org.mapstruct.*;
import java.util.List;

@Mapper(config = MapStructConfig.class)
public interface DisciplinaryCaseMapper {

    // ── DisciplinaryCase entity → DTO ─────────────────────────────────────────
    @Mapping(source = "surveyor.surveyorId",            target = "surveyorId")
    @Mapping(source = "surveyor.fullName",       target = "surveyorFullName")
    @Mapping(source = "surveyor.licenseNumber",  target = "surveyorLicenseNumber")
    @Mapping(source = "createdBy.fullNames",      target = "createdByName")
    @Mapping(target = "outcome",                 ignore = true)   // enriched in service
    @Mapping(target = "targetStatus",            ignore = true)   // form-action field only
    @Mapping(target = "transitionNote",          ignore = true)
    DisciplinaryCaseDto toDto(DisciplinaryCase entity);

    List<DisciplinaryCaseDto> toDtoList(List<DisciplinaryCase> entities);

    // ── DTO → entity (new case form submission) ───────────────────────────────
    @Mapping(target = "surveyor",     ignore = true)
    @Mapping(target = "createdBy",    ignore = true)
    @Mapping(target = "caseNumber",   ignore = true)
    @Mapping(target = "status",       ignore = true)
    @Mapping(target = "openedAt",     ignore = true)
    @Mapping(target = "closedAt",     ignore = true)
    @Mapping(target = "attachments",  ignore = true)
    @Mapping(target = "createdAt",    ignore = true)
    @Mapping(target = "updatedAt",    ignore = true)
    @Mapping(target = "deletedAt",    ignore = true)
    DisciplinaryCase toEntity(DisciplinaryCaseDto dto);

    // ── CaseDocument entity → DTO ─────────────────────────────────────────────
    @Mapping(source = "uploadedBy.fullNames", target = "uploadedByName")
    CaseDocumentDto toDocumentDto(CaseDocument entity);

    List<CaseDocumentDto> toDocumentDtoList(List<CaseDocument> entities);

    // ── CaseDocument DTO → entity ─────────────────────────────────────────────
    @Mapping(target = "disciplinaryCase", ignore = true)
    @Mapping(target = "uploadedBy",       ignore = true)
    @Mapping(target = "uploadedAt",       ignore = true)
    @Mapping(target = "createdAt",        ignore = true)
    @Mapping(target = "updatedAt",        ignore = true)
    @Mapping(target = "deletedAt",        ignore = true)
    CaseDocument toDocumentEntity(CaseDocumentDto dto);

    // ── CaseOutcome entity → DTO ──────────────────────────────────────────────
    @Mapping(source = "disciplinaryCase.disciplinaryCaseId", target = "caseId")
    @Mapping(source = "recordedBy.fullNames", target = "recordedByName")
    @Mapping(source = "createdAt",           target = "recordedAt")
    CaseOutcomeDto toOutcomeDto(CaseOutcome entity);

    // ── CaseOutcome DTO → entity ──────────────────────────────────────────────
    @Mapping(target = "disciplinaryCase", ignore = true)
    @Mapping(target = "recordedBy",       ignore = true)
    @Mapping(target = "createdAt",        ignore = true)
    @Mapping(target = "updatedAt",        ignore = true)
    @Mapping(target = "deletedAt",        ignore = true)
    CaseOutcome toOutcomeEntity(CaseOutcomeDto dto);
}
