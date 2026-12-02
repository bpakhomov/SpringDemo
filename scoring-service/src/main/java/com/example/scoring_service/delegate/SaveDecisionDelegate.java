package com.example.scoring_service.delegate;

import com.example.scoring_service.dto.ScoringDecision;
import com.example.scoring_service.enums.DecisionStatus;
import com.example.scoring_service.service.DecisionService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component("saveDecisionDelegate")
public class SaveDecisionDelegate implements JavaDelegate {

    private static final String DECISION_STATUS_VARIABLE = "decisionStatus";
    private static final String REASON_VARIABLE = "reason";
    private static final String APPROVED_ALIAS = "APPROVED";
    private static final String INVALID_DECISION_STATUS_MESSAGE_PREFIX = "Unknown decisionStatus: ";
    private static final Map<String, DecisionStatus> STATUS_BY_NAME = Map.of(
            DecisionStatus.ACCEPTED.name(), DecisionStatus.ACCEPTED,
            APPROVED_ALIAS, DecisionStatus.ACCEPTED,
            DecisionStatus.DECLINED.name(), DecisionStatus.DECLINED
    );

    private final DecisionService decisionService;

    public SaveDecisionDelegate(DecisionService decisionService) {
        this.decisionService = decisionService;
    }

    @Override
    public void execute(DelegateExecution execution) {
        int applicationId = DelegateVariableReader.extractApplicationId(execution);
        DecisionStatus status = parseDecisionStatus(execution);
        String reason = DelegateVariableReader.extractOptionalString(execution, REASON_VARIABLE);
        decisionService.saveDecision(new ScoringDecision(applicationId, status, reason));
    }

    private DecisionStatus parseDecisionStatus(DelegateExecution execution) {
        String rawStatus = DelegateVariableReader.extractRequiredString(execution, DECISION_STATUS_VARIABLE);
        DecisionStatus status = STATUS_BY_NAME.get(rawStatus);
        if (status == null) {
            throw new IllegalStateException(INVALID_DECISION_STATUS_MESSAGE_PREFIX + rawStatus);
        }
        return status;
    }
}
