package com.example.scoring_service.delegate;

import com.example.scoring_service.service.ApplicationService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindStuckApplicationsDelegateTest {

    private static final String APPLICATION_IDS_VARIABLE = "applicationIds";
    private static final int MIN_AGE_MINUTES = 5;
    private static final int BATCH_SIZE = 100;
    private static final int FIRST_APPLICATION_ID = 11;
    private static final int SECOND_APPLICATION_ID = 22;

    @Mock
    private ApplicationService applicationService;

    @Mock
    private DelegateExecution execution;

    private FindStuckApplicationsDelegate delegate;

    @BeforeEach
    void setUp() {
        delegate = new FindStuckApplicationsDelegate(applicationService, MIN_AGE_MINUTES, BATCH_SIZE);
    }

    @Nested
    class ExecuteTests {

        @Test
        void shouldSetApplicationIdsVariableWhenStuckApplicationsExist() {
            List<Integer> expectedIds = List.of(FIRST_APPLICATION_ID, SECOND_APPLICATION_ID);
            when(applicationService.findStuckApplicationIds(MIN_AGE_MINUTES, BATCH_SIZE)).thenReturn(expectedIds);

            delegate.execute(execution);

            verify(execution).setVariable(APPLICATION_IDS_VARIABLE, expectedIds);
        }

        @Test
        void shouldSetEmptyListVariableWhenNoStuckApplicationsExist() {
            List<Integer> emptyIds = List.of();
            when(applicationService.findStuckApplicationIds(MIN_AGE_MINUTES, BATCH_SIZE)).thenReturn(emptyIds);

            delegate.execute(execution);

            verify(execution).setVariable(APPLICATION_IDS_VARIABLE, emptyIds);
        }
    }
}
