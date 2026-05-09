package com.samwel.srlis.workflow.service;

import com.samwel.srlis.workflow.dto.junction.ProcessDocumentDTO;
import java.util.List;

public interface ProcessDocumentService {

    ProcessDocumentDTO createLink(ProcessDocumentDTO dto,  List<Long> documentIds);
    List<ProcessDocumentDTO> getLinksByProcessId(Long processId);
    void deleteLink(Long processId, Long documentId);
    void addLinks(Long processId, List<Long> documentIds);
    void removeLink(Long processId, Long documentId);



}