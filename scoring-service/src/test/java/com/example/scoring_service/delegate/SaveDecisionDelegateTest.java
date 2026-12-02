package com.example.scoring_service.delegate;

import com.example.scoring_service.dto.ScoringDecision;
import com.example.scoring_service.enums.DecisionStatus;
import com.example.scoring_service.service.DecisionService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SaveDecisionDelegateTest {

    private static final String APPLICATION_ID_VARIABLE = "applicationId";
    private static final String DECISION_STATUS_VARIABLE = "decisionStatus";
    private static final String REASON_VARIABLE = "reason";
    private static final int APPLICATION_ID = 42;
    private static final String ACCEPTED_STATUS = "ACCEPTED";
    private static final String APPROVED_ALIAS_STATUS = "APPROVED";
    private static final String DECLINED_STATUS = "DECLINED";
    private static final String UNKNOWN_STATUS = "PENDING";
    private static final String DECLINE_REASON = "Incorrect amount";
    private static final String EMPTY_REASON = "";

    @Mock
    private DecisionService decisionService;

    @Mock
    private DelegateExecution execution;

    private SaveDecisionDelegate delegate;

    @BeforeEach
    void setUp() {
        delegate = new SaveDecisionDelegate(decisionService);
    }

    @Nested
    class ExecuteTests {

        @Test
        void shouldSaveAcceptedDecisionWithEmptyReasonWhenReasonMissing() {
            when(execution.getVariable(APPLICATION_ID_VARIABLE)).thenReturn(APPLICATION_ID);
            when(execution.getVariable(DECISION_STATUS_VARIABLE)).thenReturn(ACCEPTED_STATUS);
            when(execution.getVariable(REASON_VARIABLE)).thenReturn(null);

            delegate.execute(execution);

            verify(decisionService).saveDecision(new ScoringDecision(APPLICATION_ID, DecisionStatus.ACCEPTED, EMPTY_REASON));
        }

        @Test
        void shouldMapApprovedAliasToAcceptedDecision() {
            when(execution.getVariable(APPLICATION_ID_VARIABLE)).thenReturn(APPLICATION_ID);
            when(execution.getVariable(DECISION_STATUS_VARIABLE)).thenReturn(APPROVED_ALIAS_STATUS);
            when(execution.getVariable(REASON_VARIABLE)).thenReturn(EMPTY_REASON);

            delegate.execute(execution);

            verify(decisionService).saveDecision(new ScoringDecision(APPLICATION_ID, DecisionStatus.ACCEPTED, EMPTY_REASON));
        }

        @Test
        void shouldSaveDeclinedDecisionWithReason() {
            when(execution.getVariable(APPLICATION_ID_VARIABLE)).thenReturn(APPLICATION_ID);
            when(execution.getVariable(DECISION_STATUS_VARIABLE)).thenReturn(DECLINED_STATUS);
            when(execution.getVariable(REASON_VARIABLE)).thenReturn(DECLINE_REASON);

            delegate.execute(execution);

            verify(decisionService).saveDecision(new ScoringDecision(APPLICATION_ID, DecisionStatus.DECLINED, DECLINE_REASON));
        }

        @Test
        void shouldThrowWhenDecisionStatusIsMissing() {
            when(execution.getVariable(APPLICATION_ID_VARIABLE)).thenReturn(APPLICATION_ID);
            when(execution.getVariable(DECISION_STATUS_VARIABLE)).thenReturn(null);

            assertThrows(IllegalStateException.class, () -> delegate.execute(execution));
        }

        @Test
        void shouldThrowWhenDecisionStatusIsUnknown() {
            when(execution.getVariable(APPLICATION_ID_VARIABLE)).thenReturn(APPLICATION_ID);
            when(execution.getVariable(DECISION_STATUS_VARIABLE)).thenReturn(UNKNOWN_STATUS);

            assertThrows(IllegalStateException.class, () -> delegate.execute(execution));
        }

        @Test
        void shouldThrowWhenApplicationIdIsMissing() {
            when(execution.getVariable(APPLICATION_ID_VARIABLE)).thenReturn(null);

            assertThrows(IllegalStateException.class, () -> delegate.execute(execution));
        }
    }
}
