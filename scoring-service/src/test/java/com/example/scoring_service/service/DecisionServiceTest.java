package com.example.scoring_service.service;

import com.example.scoring_service.dao.DecisionDao;
import com.example.scoring_service.dto.ScoringDecision;
import com.example.scoring_service.entity.Application;
import com.example.scoring_service.entity.Decision;
import com.example.scoring_service.enums.ApplicationStatus;
import com.example.scoring_service.enums.DecisionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DecisionServiceTest {

    private static final int APPLICATION_ID = 15;
    private static final String EMPTY_REASON = "";
    private static final String DECLINE_REASON = "Incorrect term";

    @Mock
    private DecisionDao decisionDao;

    @Mock
    private ApplicationService applicationService;

    private DecisionService decisionService;

    @BeforeEach
    void setUp() {
        decisionService = new DecisionService(decisionDao, applicationService);
    }

    @Test
    void hasDecisionForApplicationShouldDelegateToDao() {
        when(decisionDao.existsByApplicationId(APPLICATION_ID)).thenReturn(true);

        boolean actualResult = decisionService.hasDecisionForApplication(APPLICATION_ID);

        assertTrue(actualResult);
    }

    @Nested
    class SaveDecisionTests {

        @Test
        void shouldPersistDecisionWithExpectedStatus() {
            stubUnlockedApplication();
            ArgumentCaptor<Decision> decisionCaptor = ArgumentCaptor.forClass(Decision.class);

            decisionService.saveDecision(new ScoringDecision(APPLICATION_ID, DecisionStatus.DECLINED, DECLINE_REASON));

            verify(decisionDao).save(decisionCaptor.capture());
            assertEquals(DecisionStatus.DECLINED, decisionCaptor.getValue().getStatus());
        }

        @Test
        void shouldPersistDecisionWithExpectedReason() {
            stubUnlockedApplication();
            ArgumentCaptor<Decision> decisionCaptor = ArgumentCaptor.forClass(Decision.class);

            decisionService.saveDecision(new ScoringDecision(APPLICATION_ID, DecisionStatus.DECLINED, DECLINE_REASON));

            verify(decisionDao).save(decisionCaptor.capture());
            assertEquals(DECLINE_REASON, decisionCaptor.getValue().getReason());
        }

        @Test
        void shouldUpdateApplicationStatusToAcceptedWhenDecisionAccepted() {
            stubUnlockedApplication();

            decisionService.saveDecision(new ScoringDecision(APPLICATION_ID, DecisionStatus.ACCEPTED, EMPTY_REASON));

            verify(applicationService).updateApplicationStatus(APPLICATION_ID, ApplicationStatus.ACCEPTED);
        }

        @Test
        void shouldUpdateApplicationStatusToDeclinedWhenDecisionDeclined() {
            stubUnlockedApplication();

            decisionService.saveDecision(new ScoringDecision(APPLICATION_ID, DecisionStatus.DECLINED, DECLINE_REASON));

            verify(applicationService).updateApplicationStatus(APPLICATION_ID, ApplicationStatus.DECLINED);
        }

        @Test
        void shouldNotPersistDuplicateDecisionWhenConcurrentInstanceAlreadySavedDecision() {
            when(applicationService.lockApplicationById(APPLICATION_ID)).thenReturn(new Application());
            when(decisionDao.existsByApplicationId(APPLICATION_ID)).thenReturn(true);

            decisionService.saveDecision(new ScoringDecision(APPLICATION_ID, DecisionStatus.DECLINED, DECLINE_REASON));

            verify(decisionDao, never()).save(any());
        }

        @Test
        void shouldNotOverwriteApplicationStatusWhenConcurrentInstanceAlreadySavedDecision() {
            when(applicationService.lockApplicationById(APPLICATION_ID)).thenReturn(new Application());
            when(decisionDao.existsByApplicationId(APPLICATION_ID)).thenReturn(true);

            decisionService.saveDecision(new ScoringDecision(APPLICATION_ID, DecisionStatus.DECLINED, DECLINE_REASON));

            verify(applicationService, never()).updateApplicationStatus(anyInt(), any());
        }

        private void stubUnlockedApplication() {
            when(applicationService.lockApplicationById(APPLICATION_ID)).thenReturn(new Application());
            when(decisionDao.existsByApplicationId(APPLICATION_ID)).thenReturn(false);
        }
    }
}
