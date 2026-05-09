package com.samwel.srlis.actor.service;

import com.samwel.srlis.actor.dto.SurveyorDTO;
import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.actor.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface SurveyorService {
    Page<SurveyorDTO> getSurveyors(String searchTerm, Pageable pageable);
    SurveyorDTO getSurveyorByUserId(Long userId);
    void deleteSurveyor(Long userId); // Deletes the surveyor role for a user
    SurveyorDTO getSurveyorBySurveyorId(Long surveyorId);
    SurveyorDTO updateSurveyor(Long surveyorId, SurveyorDTO surveyorDTO);
    SurveyorDTO registerSurveyor(Surveyor surveyor, Map<String, MultipartFile> fileMap, User currentUser, boolean isAvailable, Surveyor savedSurveyor);
    Optional<Surveyor> getBySurveyorId(Long surveyorId);
    boolean isActiveApplicant(Surveyor surveyor);
    List<SurveyorDTO> getAllSurveyors();

}
