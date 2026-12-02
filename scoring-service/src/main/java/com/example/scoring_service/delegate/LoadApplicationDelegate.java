package com.example.scoring_service.delegate;

import com.example.scoring_service.dto.ApplicationScoringData;
import com.example.scoring_service.service.ScoringService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("loadApplicationDelegate")
public class LoadApplicationDelegate implements JavaDelegate {

    private static final String AMOUNT_VARIABLE = "amount";
    private static final String TERM_DAYS_VARIABLE = "termDays";
    private static final String APPLICANT_AGE_VARIABLE = "applicantAge";
    private static final String ALREADY_DECIDED_VARIABLE = "alreadyDecided";

    private final ScoringService scoringService;

    public LoadApplicationDelegate(ScoringService scoringService) {
        this.scoringService = scoringService;
    }

    @Override
    public void execute(DelegateExecution execution) {
        int applicationId = DelegateVariableReader.extractApplicationId(execution);
        ApplicationScoringData data = scoringService.loadScoringData(applicationId);
        execution.setVariable(ALREADY_DECIDED_VARIABLE, data.alreadyDecided());
        execution.setVariable(AMOUNT_VARIABLE, data.amount());
        execution.setVariable(TERM_DAYS_VARIABLE, data.termDays());
        execution.setVariable(APPLICANT_AGE_VARIABLE, data.applicantAge());
    }
}
