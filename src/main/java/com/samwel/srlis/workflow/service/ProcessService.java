package com.samwel.srlis.workflow.service;

import com.samwel.srlis.workflow.dto.DocumentDTO;
import com.samwel.srlis.workflow.dto.ProcessDTO;
import com.samwel.srlis.workflow.dto.junction.ProcessDocumentDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface ProcessService {
    Page<ProcessDTO> getProcesses(String searchTerm, Pageable pageable);
    ProcessDTO createProcess(ProcessDTO processDTO);
    ProcessDTO getProcessById(Long processId);
    ProcessDTO updateProcess(Long processId, ProcessDTO processDTO);
    void deleteProcess(Long processId);
    ProcessDTO getProcessByName(String name);
    void updateProcessDocuments(Long processId, List<Long> newDocumentIds);
    ProcessDocumentDTO getAssignmentDTOForProcess(Long processId);

    void addStageToProcess(Long processId);

}