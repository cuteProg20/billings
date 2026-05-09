package com.samwel.srlis.workflow.controller;


import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.actor.service.UserService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.entity.ApprovalStage;
import com.samwel.srlis.workflow.entity.junction.ApplicationApproval;
import com.samwel.srlis.workflow.mapper.junction.ApplicationApprovalMapper;
import com.samwel.srlis.workflow.repository.ApplicationApprovalRepository;
import com.samwel.srlis.workflow.repository.ApplicationRepository;
import com.samwel.srlis.workflow.repository.ApprovalStageRepository;
import com.samwel.srlis.workflow.service.ApplicationApprovalService;
import com.samwel.srlis.workflow.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDateTime;
import java.util.Optional;


@Controller
@RequestMapping("/workflows/application-approvals")
@RequiredArgsConstructor
@Slf4j
public class ApplicationApprovalController {


    private final ApplicationApprovalService applicationApprovalService;
    private final ApplicationService applicationService;
    private final UserService userService;
    private final ApplicationApprovalRepository applicationApprovalRepository;
    private final ApplicationRepository applicationRepository;
    private final ApprovalStageRepository approvalStageRepository;
    private final ApplicationApprovalMapper applicationApprovalMapper;

    @PostMapping("/{applicationId}/action")
    public String processApprovalAction(
            @PathVariable("applicationId") Long applicationId,
            @RequestParam("action") String action,
            @RequestParam(value = "actionComments", required = false) String comment,
            RedirectAttributes redirectAttributes,
            Authentication authentication) {

        log.info("Processing action '{}' for application ID: {}", action, applicationId);

        boolean rollbackOccurred = false;
        Integer rollbackSequence = null;  // declare here so it's in scope for the message

        try {
            User currentUser = userService.getCurrentUser(authentication);
            Application application = applicationRepository.findById(applicationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Application", "id", applicationId));

            if (!"APPROVE".equalsIgnoreCase(action) && !"REJECT".equalsIgnoreCase(action)) {
                throw new IllegalArgumentException("Invalid action: must be APPROVE or REJECT");
            }

            boolean isApprove = "APPROVE".equalsIgnoreCase(action);

            // ── Update current approval record ────────────────────────────────
            Optional<ApplicationApproval> currentApprovalOpt = applicationApprovalRepository
                    .findByApplicationApplicationIdAndIsCurrentTrue(application.getApplicationId());

            if (currentApprovalOpt.isPresent()) {
                ApplicationApproval current = currentApprovalOpt.get();
                current.setIsCurrent(false);
                current.setUpdatedAt(LocalDateTime.now());
                current.setActedBy(currentUser.getEmail());
                current.setActedAt(LocalDateTime.now());
                current.setAction(isApprove ?
                        ApplicationApproval.ApprovalAction.APPROVED :
                        ApplicationApproval.ApprovalAction.REJECTED);
                current.setComments(StringUtils.trimAllWhitespace(comment));
                applicationApprovalRepository.save(current);
            }

            if (isApprove) {
                // ── APPROVE ───────────────────────────────────────────────────
                Optional<ApprovalStage> nextStageOpt = approvalStageRepository
                        .findByProcessProcessIdAndSequence(
                                application.getProcessId(),
                                application.getCurrentSequence() + 1);

                if (nextStageOpt.isPresent()) {
                    ApprovalStage next = nextStageOpt.get();
                    // create next approval record...
                    ApplicationApproval nextApproval = new ApplicationApproval();
                    // ... (your existing code for nextApproval)
                    applicationApprovalRepository.save(nextApproval);

                    application.setCurrentSequence(next.getSequence());
                    application.setCurrentStageName(next.getApprovalFLow());
                    application.setCurrentApprovalLevel(next.getApprovalFLow());
                    application.setStatus(Application.ApplicationStatus.IN_PROGRESS);
                } else {
                    application.setStatus(Application.ApplicationStatus.APPROVED);
                    application.setCurrentSequence(null);
                    application.setCurrentStageName(null);
                    application.setCurrentApprovalLevel(null);
                }
            } else {
                // ── REJECT + ROLLBACK ─────────────────────────────────────────
                ApprovalStage currentStage = approvalStageRepository
                        .findByProcessProcessIdAndSequence(
                                application.getProcessId(),
                                application.getCurrentSequence())
                        .orElseThrow(() -> new IllegalStateException("Current stage not found"));

                // Try to determine rollback target
                if (currentStage.getRollbackSequence() != null) {
                    rollbackSequence = currentStage.getRollbackSequence();
                } else if (StringUtils.hasText(currentStage.getRollbackApprovalLevel())) {
                    Optional<ApprovalStage> targetOpt = approvalStageRepository
                            .findByProcessProcessIdAndApprovalFLow(
                                    application.getProcessId(),
                                    currentStage.getRollbackApprovalLevel());
                    if (targetOpt.isPresent()) {
                        rollbackSequence = targetOpt.get().getSequence();
                    }
                }

                if (rollbackSequence != null && rollbackSequence > 0 && rollbackSequence < application.getCurrentSequence()) {
                    Optional<ApprovalStage> targetOpt = approvalStageRepository
                            .findByProcessProcessIdAndSequence(
                                    application.getProcessId(), rollbackSequence);

                    if (targetOpt.isPresent()) {
                        ApprovalStage target = targetOpt.get();

                        ApplicationApproval rollbackApproval = new ApplicationApproval();
                        rollbackApproval.setApplication(application);
                        rollbackApproval.setApprovalStage(target);
                        rollbackApproval.setCreatedAt(LocalDateTime.now());
                        rollbackApproval.setIsCurrent(true);
                        rollbackApproval.setCreatedBy("SYSTEM_ROLLBACK");
                        rollbackApproval.setAction(ApplicationApproval.ApprovalAction.ROLLED_BACK);
                        rollbackApproval.setComments("Rolled back from seq " + application.getCurrentSequence() +
                                (StringUtils.hasText(comment) ? " - " + comment : ""));

                        applicationApprovalRepository.save(rollbackApproval);

                        application.setCurrentSequence(target.getSequence());
                        application.setCurrentStageName(target.getApprovalFLow());
                        application.setCurrentApprovalLevel(target.getApprovalFLow());
                        application.setStatus(Application.ApplicationStatus.RETURNED_FOR_REVISION);

                        rollbackOccurred = true;
                    }
                }

                if (!rollbackOccurred) {
                    application.setStatus(Application.ApplicationStatus.REJECTED);
                    application.setCurrentSequence(null);
                    application.setCurrentStageName(null);
                    application.setCurrentApprovalLevel(null);
                }
            }

            application.setUpdatedAt(LocalDateTime.now());
            applicationRepository.save(application);

            // ── Build user-friendly message ─────────────────────────────────
            String message;
            if (isApprove) {
                message = "Application approved successfully.";
            } else {
                message = "Application rejected";
                if (rollbackOccurred) {
                    message += " and rolled back to stage " + rollbackSequence + ".";
                } else {
                    message += ".";
                }
            }

            if (StringUtils.hasText(comment)) {
                message += " Comment added.";
            }

            redirectAttributes.addFlashAttribute("success", message);

        } catch (Exception e) {
            log.error("Failed to process action '{}' on application {}: {}", action, applicationId, e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Action failed: " + e.getMessage());
        }

        return "redirect:/workflows/applications/" + applicationId + "/edit";
    }

}
