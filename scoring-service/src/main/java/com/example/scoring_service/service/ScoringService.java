package com.example.scoring_service.service;

import com.example.scoring_service.dto.ApplicationScoringData;
import com.example.scoring_service.dto.cache.ApplicationCacheDto;
import com.example.scoring_service.enums.ApplicationStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;

@Service
public class ScoringService {

    private final ApplicationService applicationService;
    private final DecisionService decisionService;

    public ScoringService(ApplicationService applicationService, DecisionService decisionService) {
        this.applicationService = applicationService;
        this.decisionService = decisionService;
    }

    @Transactional(readOnly = true)
    public ApplicationScoringData loadScoringData(int applicationId) {
        ApplicationCacheDto application = applicationService.getApplicationById(applicationId);
        boolean alreadyDecided = hasExistingDecision(applicationId, application.status());
        int applicantAge = calculateApplicantAge(application.birthday());
        return new ApplicationScoringData(application.amount(), application.termDays(), applicantAge, alreadyDecided);
    }

    private boolean hasExistingDecision(int applicationId, String status) {
        return !ApplicationStatus.IN_PROGRESS.name().equals(status)
                || decisionService.hasDecisionForApplication(applicationId);
    }

    private int calculateApplicantAge(String birthdayIso) {
        LocalDate birthday = LocalDate.parse(birthdayIso);
        return Period.between(birthday, LocalDate.now()).getYears();
    }
}
