package com.example.scoring_service.delegate;

import com.example.scoring_service.service.DecisionService;
import com.example.scoring_service.service.ScoringService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("saveDecisionDelegate")
public class SaveDecisionDelegate implements JavaDelegate {
    private static final String APPLICATION_ID_VARIABLE = "applicationId";
    private static final String APPROVED_VARIABLE = "approved";
    private static final String REASON_VARIABLE = "reason";
    private static final String INVALID_APPLICATION_ID_MESSAGE = "Missing or invalid applicationId";
    private static final String INVALID_SCORING_RESULT_MESSAGE = "Missing or invalid scoring result";

    private final DecisionService decisionService;

    public SaveDecisionDelegate(DecisionService decisionService) {
        this.decisionService = decisionService;
    }

    @Override
    public void execute(DelegateExecution execution) {
        ScoringService.ScoringResult scoringResult = extractScoringResult(execution);
        int applicationId = extractApplicationId(execution);
        decisionService.saveDecision(applicationId, scoringResult);
    }

    private ScoringService.ScoringResult extractScoringResult(DelegateExecution execution) {
        Object approvedVariable = execution.getVariable(APPROVED_VARIABLE);
        Object reasonVariable = execution.getVariable(REASON_VARIABLE);

        if (approvedVariable instanceof Boolean approved && reasonVariable instanceof String reason) {
            return new ScoringService.ScoringResult(approved, reason);
        }
        throw new IllegalStateException(INVALID_SCORING_RESULT_MESSAGE);
    }

    private int extractApplicationId(DelegateExecution execution) {
        Object value = execution.getVariable(APPLICATION_ID_VARIABLE);
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new IllegalStateException(INVALID_APPLICATION_ID_MESSAGE);
    }
}
