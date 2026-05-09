package com.samwel.srlis.workflow.service;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.workflow.dto.ApplicationDTO;
import com.samwel.srlis.workflow.dto.junction.ApplicationApprovalDTO;
import com.samwel.srlis.workflow.entity.Application;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface ApplicationService {
    Page<ApplicationDTO> getApplications(String searchTerm, Pageable pageable);
    ApplicationDTO getApplicationById(Long applicationId);
    ApplicationDTO updateApplication(Long applicationId, ApplicationDTO applicationDTO);
    ApplicationDTO update(ApplicationDTO applicationDTO);
    void deleteApplication(Long applicationId);
    Long getCurrentApprovalId(Long applicationId);
    List<ApplicationApprovalDTO> getApprovalHistory(Long applicationId);
    void initiateRegistrationSurveyorWorkflow(Surveyor surveyor, Map<String, MultipartFile> fileMap, User user);
    void initiateRegistrationWorkflow(Application app, Map<String, MultipartFile> fileMap, User user);
    ApplicationDTO create(ApplicationDTO application);
    void update(Long applicationId, ApplicationDTO applicationDTO);
    void processDecision(Long id, Application.ApplicationStatus status, String comments);

    ApplicationDTO saveDraft(Long applicationId, ApplicationDTO dto);
    ApplicationDTO submit(Long applicationId);
    ApplicationDTO findById(Long applicationId);
    Page<ApplicationDTO> findByUser(Long userId, Pageable pageable);
    Page<ApplicationDTO> findByStatus(Application.ApplicationStatus status, Pageable pageable);
    List<ApplicationDTO> findPaidAwaitingReview();
    ApplicationDTO assignToReview(Long applicationId, Long staffUserId);
    ApplicationDTO approve(Long applicationId, Long staffUserId);
    ApplicationDTO reject(Long applicationId, Long staffUserId, String reason);
    ApplicationDTO returnForRevision(Long applicationId, Long staffUserId, String notes);

    /** Upload a requirement document. */
    ApplicationDTO uploadAttachment(Long applicationId, MultipartFile file, String fieldName);

    /** Delete an attachment (only while status = SUBMITTED). */
    void deleteAttachment(Long applicationId, Long attachmentId);
}
