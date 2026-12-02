package com.example.scoring_service.delegate;

import com.example.scoring_service.dto.ApplicationScoringData;
import com.example.scoring_service.service.ScoringService;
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
class LoadApplicationDelegateTest {

    private static final String APPLICATION_ID_VARIABLE = "applicationId";
    private static final String ALREADY_DECIDED_VARIABLE = "alreadyDecided";
    private static final String AMOUNT_VARIABLE = "amount";
    private static final String TERM_DAYS_VARIABLE = "termDays";
    private static final String APPLICANT_AGE_VARIABLE = "applicantAge";
    private static final int APPLICATION_ID = 42;
    private static final int AMOUNT = 15000;
    private static final int TERM_DAYS = 14;
    private static final int APPLICANT_AGE = 30;
    private static final String INVALID_VARIABLE_VALUE = "invalid";

    @Mock
    private ScoringService scoringService;

    @Mock
    private DelegateExecution execution;

    private LoadApplicationDelegate delegate;

    @BeforeEach
    void setUp() {
        delegate = new LoadApplicationDelegate(scoringService);
    }

    @Nested
    class ExecuteTests {

        @Test
        void shouldSetAlreadyDecidedVariable() {
            stubScoringData(true);

            delegate.execute(execution);

            verify(execution).setVariable(ALREADY_DECIDED_VARIABLE, true);
        }

        @Test
        void shouldSetAmountVariable() {
            stubScoringData(false);

            delegate.execute(execution);

            verify(execution).setVariable(AMOUNT_VARIABLE, AMOUNT);
        }

        @Test
        void shouldSetTermDaysVariable() {
            stubScoringData(false);

            delegate.execute(execution);

            verify(execution).setVariable(TERM_DAYS_VARIABLE, TERM_DAYS);
        }

        @Test
        void shouldSetApplicantAgeVariable() {
            stubScoringData(false);

            delegate.execute(execution);

            verify(execution).setVariable(APPLICANT_AGE_VARIABLE, APPLICANT_AGE);
        }

        @Test
        void shouldAcceptLongApplicationIdVariable() {
            when(execution.getVariable(APPLICATION_ID_VARIABLE)).thenReturn(Long.valueOf(APPLICATION_ID));
            when(scoringService.loadScoringData(APPLICATION_ID))
                    .thenReturn(new ApplicationScoringData(AMOUNT, TERM_DAYS, APPLICANT_AGE, false));

            delegate.execute(execution);

            verify(scoringService).loadScoringData(APPLICATION_ID);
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

        private void stubScoringData(boolean alreadyDecided) {
            when(execution.getVariable(APPLICATION_ID_VARIABLE)).thenReturn(APPLICATION_ID);
            when(scoringService.loadScoringData(APPLICATION_ID))
                    .thenReturn(new ApplicationScoringData(AMOUNT, TERM_DAYS, APPLICANT_AGE, alreadyDecided));
        }
    }
}
