package com.example.scoring_service.service;

import com.example.scoring_service.dto.cache.ApplicationCacheDto;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;

@Service
public class ScoringService {

    private static final int MIN_AMOUNT = 1000;
    private static final int MAX_AMOUNT = 30000;
    private static final int MIN_TERM_DAYS = 3;
    private static final int MAX_TERM_DAYS = 30;
    private static final int MIN_APPLICANT_AGE = 18;
    private static final int MAX_APPLICANT_AGE = 60;
    private static final String INVALID_AMOUNT_REASON = "Incorrect amount";
    private static final String INVALID_TERM_REASON = "Incorrect term";
    private static final String INVALID_AGE_REASON = "Unsuitable age";
    private static final String APPROVED_REASON = "";

    private final ApplicationService applicationService;

    public ScoringService(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    public ScoringResult scoreApplication(int applicationId) {
        ApplicationCacheDto application = applicationService.getApplicationById(applicationId);
        return evaluateApplication(application);
    }

    private ScoringResult evaluateApplication(ApplicationCacheDto application) {
        if (!isAmountValid(application.amount())) {
            return new ScoringResult(false, INVALID_AMOUNT_REASON);
        }
        if (!isTermValid(application.termDays())) {
            return new ScoringResult(false, INVALID_TERM_REASON);
        }
        if (!isApplicantAgeValid(application.birthday())) {
            return new ScoringResult(false, INVALID_AGE_REASON);
        }
        return new ScoringResult(true, APPROVED_REASON);
    }

    private boolean isAmountValid(int amount) {
        return amount >= MIN_AMOUNT && amount <= MAX_AMOUNT;
    }

    private boolean isTermValid(int termDays) {
        return termDays >= MIN_TERM_DAYS && termDays <= MAX_TERM_DAYS;
    }

    private boolean isApplicantAgeValid(String birthdayIso) {
        LocalDate birthday = LocalDate.parse(birthdayIso);
        int applicantAge = Period.between(birthday, LocalDate.now()).getYears();
        return applicantAge >= MIN_APPLICANT_AGE && applicantAge <= MAX_APPLICANT_AGE;
    }

    public record ScoringResult(boolean approved, String reason) {}
}
