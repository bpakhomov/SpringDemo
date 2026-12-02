package com.example.scoring_service.service;

import com.example.scoring_service.dto.ApplicationScoringData;
import com.example.scoring_service.dto.cache.ApplicationCacheDto;
import com.example.scoring_service.exception.ApplicationNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScoringServiceTest {

    private static final int APPLICATION_ID = 10;
    private static final int USER_ID = 5;
    private static final int AMOUNT = 15000;
    private static final int TERM_DAYS = 14;
    private static final int EXPECTED_AGE = 30;
    private static final int AGE_BEFORE_BIRTHDAY_OFFSET_YEARS = 31;
    private static final int EXPECTED_AGE_BEFORE_BIRTHDAY = 30;
    private static final int ONE_DAY = 1;
    private static final String IN_PROGRESS_STATUS = "IN_PROGRESS";
    private static final String ACCEPTED_STATUS = "ACCEPTED";
    private static final String APPLICATION_NOT_FOUND_MESSAGE = "Application not found";

    @Mock
    private ApplicationService applicationService;

    @Mock
    private DecisionService decisionService;

    private ScoringService scoringService;

    @BeforeEach
    void setUp() {
        scoringService = new ScoringService(applicationService, decisionService);
    }

    @Nested
    class LoadScoringDataTests {

        @Test
        void shouldReturnScoringDataWithCalculatedAgeWhenNotDecided() {
            String birthday = LocalDate.now().minusYears(EXPECTED_AGE).toString();
            ApplicationCacheDto application = buildApplication(birthday, IN_PROGRESS_STATUS);
            when(applicationService.getApplicationById(APPLICATION_ID)).thenReturn(application);
            when(decisionService.hasDecisionForApplication(APPLICATION_ID)).thenReturn(false);

            ApplicationScoringData result = scoringService.loadScoringData(APPLICATION_ID);

            assertEquals(new ApplicationScoringData(AMOUNT, TERM_DAYS, EXPECTED_AGE, false), result);
        }

        @Test
        void shouldMarkAlreadyDecidedWhenStatusIsNotInProgressWithoutQueryingDecisions() {
            String birthday = LocalDate.now().minusYears(EXPECTED_AGE).toString();
            ApplicationCacheDto application = buildApplication(birthday, ACCEPTED_STATUS);
            when(applicationService.getApplicationById(APPLICATION_ID)).thenReturn(application);

            scoringService.loadScoringData(APPLICATION_ID);

            verify(decisionService, never()).hasDecisionForApplication(APPLICATION_ID);
        }

        @Test
        void shouldReturnAlreadyDecidedTrueWhenStatusIsFinal() {
            String birthday = LocalDate.now().minusYears(EXPECTED_AGE).toString();
            ApplicationCacheDto application = buildApplication(birthday, ACCEPTED_STATUS);
            when(applicationService.getApplicationById(APPLICATION_ID)).thenReturn(application);

            ApplicationScoringData result = scoringService.loadScoringData(APPLICATION_ID);

            assertTrue(result.alreadyDecided());
        }

        @Test
        void shouldReturnAlreadyDecidedTrueWhenDecisionExistsDespiteStaleCacheStatus() {
            String birthday = LocalDate.now().minusYears(EXPECTED_AGE).toString();
            ApplicationCacheDto application = buildApplication(birthday, IN_PROGRESS_STATUS);
            when(applicationService.getApplicationById(APPLICATION_ID)).thenReturn(application);
            when(decisionService.hasDecisionForApplication(APPLICATION_ID)).thenReturn(true);

            ApplicationScoringData result = scoringService.loadScoringData(APPLICATION_ID);

            assertTrue(result.alreadyDecided());
        }

        @Test
        void shouldReturnAlreadyDecidedFalseWhenInProgressAndNoDecisionExists() {
            String birthday = LocalDate.now().minusYears(EXPECTED_AGE).toString();
            ApplicationCacheDto application = buildApplication(birthday, IN_PROGRESS_STATUS);
            when(applicationService.getApplicationById(APPLICATION_ID)).thenReturn(application);
            when(decisionService.hasDecisionForApplication(APPLICATION_ID)).thenReturn(false);

            ApplicationScoringData result = scoringService.loadScoringData(APPLICATION_ID);

            assertFalse(result.alreadyDecided());
        }

        @Test
        void shouldSubtractOneYearWhenBirthdayIsTomorrow() {
            String birthday = LocalDate.now().minusYears(AGE_BEFORE_BIRTHDAY_OFFSET_YEARS).plusDays(ONE_DAY).toString();
            ApplicationCacheDto application = buildApplication(birthday, IN_PROGRESS_STATUS);
            when(applicationService.getApplicationById(APPLICATION_ID)).thenReturn(application);
            when(decisionService.hasDecisionForApplication(APPLICATION_ID)).thenReturn(false);

            ApplicationScoringData result = scoringService.loadScoringData(APPLICATION_ID);

            assertEquals(EXPECTED_AGE_BEFORE_BIRTHDAY, result.applicantAge());
        }

        @Test
        void shouldPropagateExceptionWhenApplicationDoesNotExist() {
            when(applicationService.getApplicationById(APPLICATION_ID))
                    .thenThrow(new ApplicationNotFoundException(APPLICATION_NOT_FOUND_MESSAGE));

            assertThrows(ApplicationNotFoundException.class, () -> scoringService.loadScoringData(APPLICATION_ID));
        }

        private ApplicationCacheDto buildApplication(String birthday, String status) {
            return new ApplicationCacheDto(APPLICATION_ID, USER_ID, AMOUNT, TERM_DAYS, birthday, status);
        }
    }
}
