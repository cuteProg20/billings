package com.samwel.srlis.actor.utils;

import org.springframework.stereotype.Component;
import java.util.*;
import java.util.stream.Collectors;

@Component("surveyorUniversityValidator")
public class SurveyorUniversityValidator {

    private static final Map<String, String> ACCREDITED_SURVEYING_INSTITUTIONS = Map.of(
            "ARU", "Ardhi University",
            "UDSM", "University of Dar es Salaam",
            "MUST", "Mbeya University of Science and Technology",
            "DIT", "Dar es Salaam Institute of Technology",
            "SUA", "Sokoine University of Agriculture",
            "SJUIT", "St. Joseph University In Tanzania"
    );

    private static final Set<String> CORE_SURVEYING_PROGRAMS = Set.of(
            "BSc. Geomatics",
            "BSc. Land Surveying",
            "BSc. Geoinformatics",
            "BSc. Quantity Surveying",
            "BSc. Land Management and Valuation",
            "BSc. Geographical Information Systems",
            "BSc. Civil Engineering"
    );

    // Added the Bachelor Degree fields from your previous ErpDegreeValidator
    private static final Set<String> BACHELOR_DEGREE_FIELDS = Set.of(
            "BSc. Mechanical Engineering",
            "BSc. Chemical and Process Engineering",
            "BSc. Mining Engineering",
            "BSc. Environmental Engineering",
            "BSc. Structural Engineering",
            "Diploma in Land Surveying",
            "Diploma in Geomatics"
    );

    // ==========================================
    // Superb Getters for Thymeleaf
    // ==========================================

    public Set<String> getUniversityNames() {
        return new TreeSet<>(ACCREDITED_SURVEYING_INSTITUTIONS.values());
    }

    public Set<String> getCoreSurveyingPrograms() {
        return new TreeSet<>(CORE_SURVEYING_PROGRAMS);
    }

    public Set<String> getBachelorDegreeFields() {
        return new TreeSet<>(BACHELOR_DEGREE_FIELDS);
    }

    // ==========================================
    // Validation Logic
    // ==========================================

    /**
     * Validates if the degree field is recognized by TCU/ERB.
     */
    public boolean isValidBachelorDegreeField(String field) {
        if (field == null || field.trim().isEmpty()) return false;
        String normalized = field.trim().toUpperCase();
        return BACHELOR_DEGREE_FIELDS.stream()
                .anyMatch(f -> f.toUpperCase().equals(normalized));
    }

    public boolean isValidTanzanianUniversity(String universityName) {
        if (universityName == null || universityName.isBlank()) return false;
        String input = universityName.trim().toUpperCase();
        Set<String> normalizedUnis = ACCREDITED_SURVEYING_INSTITUTIONS.values().stream()
                .map(String::toUpperCase).collect(Collectors.toSet());
        return ACCREDITED_SURVEYING_INSTITUTIONS.keySet().contains(input) || normalizedUnis.contains(input);
    }
}