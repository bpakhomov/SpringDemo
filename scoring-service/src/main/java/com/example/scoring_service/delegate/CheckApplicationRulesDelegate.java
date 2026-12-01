package com.example.scoring_service.delegate;

import com.example.scoring_service.service.ScoringService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("checkApplicationRulesDelegate")
public class CheckApplicationRulesDelegate implements JavaDelegate {

    private static final String APPLICATION_ID_VARIABLE = "applicationId";
    private static final String APPROVED_VARIABLE = "approved";
    private static final String REASON_VARIABLE = "reason";
    private static final String INVALID_APPLICATION_ID_MESSAGE = "Missing or invalid applicationId";

    private final ScoringService scoringService;

    public CheckApplicationRulesDelegate(ScoringService scoringService) {
        this.scoringService = scoringService;
    }

    @Override
    public void execute(DelegateExecution execution) {
        ScoringService.ScoringResult result = scoringService.scoreApplication(extractApplicationId(execution));
        execution.setVariable(APPROVED_VARIABLE, result.approved());
        execution.setVariable(REASON_VARIABLE, result.reason());
    }

    private int extractApplicationId(DelegateExecution execution) {
        Object value = execution.getVariable(APPLICATION_ID_VARIABLE);
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new IllegalStateException(INVALID_APPLICATION_ID_MESSAGE);
    }
}
