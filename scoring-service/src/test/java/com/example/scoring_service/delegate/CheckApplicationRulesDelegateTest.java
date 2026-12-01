package com.example.scoring_service.delegate;

import com.example.scoring_service.service.ScoringService;
import com.example.scoring_service.service.ScoringService.ScoringResult;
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
class CheckApplicationRulesDelegateTest {

    private static final String APPLICATION_ID_VARIABLE = "applicationId";
    private static final String APPROVED_VARIABLE = "approved";
    private static final String REASON_VARIABLE = "reason";
    private static final int APPLICATION_ID = 42;
    private static final String DECLINE_REASON = "Incorrect amount";
    private static final String EMPTY_REASON = "";
    private static final String INVALID_VARIABLE_VALUE = "invalid";

    @Mock
    private ScoringService scoringService;

    @Mock
    private DelegateExecution execution;

    private CheckApplicationRulesDelegate delegate;

    @BeforeEach
    void setUp() {
        delegate = new CheckApplicationRulesDelegate(scoringService);
    }

    @Nested
    class ExecuteTests {

        @Test
        void shouldSetApprovedVariableFromScoringResult() {
            when(execution.getVariable(APPLICATION_ID_VARIABLE)).thenReturn(APPLICATION_ID);
            when(scoringService.scoreApplication(APPLICATION_ID)).thenReturn(new ScoringResult(true, EMPTY_REASON));

            delegate.execute(execution);

            verify(execution).setVariable(APPROVED_VARIABLE, true);
        }

        @Test
        void shouldSetReasonVariableFromScoringResult() {
            when(execution.getVariable(APPLICATION_ID_VARIABLE)).thenReturn(Long.valueOf(APPLICATION_ID));
            when(scoringService.scoreApplication(APPLICATION_ID)).thenReturn(new ScoringResult(false, DECLINE_REASON));

            delegate.execute(execution);

            verify(execution).setVariable(REASON_VARIABLE, DECLINE_REASON);
        }

        @Test
        void shouldThrowWhenApplicationIdVariableIsMissing() {
            when(execution.getVariable(APPLICATION_ID_VARIABLE)).thenReturn(null);

            assertThrows(IllegalStateException.class, () -> delegate.execute(execution));
        }

        @Test
        void shouldThrowWhenApplicationIdVariableIsNotNumeric() {
            when(execution.getVariable(APPLICATION_ID_VARIABLE)).thenReturn(INVALID_VARIABLE_VALUE);

            assertThrows(IllegalStateException.class, () -> delegate.execute(execution));
        }
    }
}
