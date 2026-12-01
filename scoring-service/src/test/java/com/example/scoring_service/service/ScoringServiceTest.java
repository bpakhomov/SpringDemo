package com.example.scoring_service.service;

import com.example.scoring_service.dto.cache.ApplicationCacheDto;
import com.example.scoring_service.exception.ApplicationNotFoundException;
import com.example.scoring_service.service.ScoringService.ScoringResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScoringServiceTest {

    private static final int APPLICATION_ID = 10;
    private static final int USER_ID = 5;
    private static final int VALID_AMOUNT = 15000;
    private static final int MIN_AMOUNT = 1000;
    private static final int MAX_AMOUNT = 30000;
    private static final int BELOW_MIN_AMOUNT = 999;
    private static final int ABOVE_MAX_AMOUNT = 30001;
    private static final int VALID_TERM_DAYS = 14;
    private static final int MIN_TERM_DAYS = 3;
    private static final int MAX_TERM_DAYS = 30;
    private static final int BELOW_MIN_TERM_DAYS = 2;
    private static final int ABOVE_MAX_TERM_DAYS = 31;
    private static final int VALID_AGE = 30;
    private static final int MIN_AGE = 18;
    private static final int MAX_AGE = 60;
    private static final int BELOW_MIN_AGE = 17;
    private static final int ABOVE_MAX_AGE = 61;
    private static final String APPLICATION_STATUS = "IN_PROGRESS";
    private static final String INVALID_AMOUNT_REASON = "Incorrect amount";
    private static final String INVALID_TERM_REASON = "Incorrect term";
    private static final String INVALID_AGE_REASON = "Unsuitable age";
    private static final String EMPTY_REASON = "";
    private static final String APPLICATION_NOT_FOUND_MESSAGE = "Application not found";

    @Mock
    private ApplicationService applicationService;

    private ScoringService scoringService;

    @BeforeEach
    void setUp() {
        scoringService = new ScoringService(applicationService);
    }

    @Nested
    class ScoreApplicationTests {

        @Test
        void shouldApproveWhenValuesAreInsideBounds() {
            ApplicationCacheDto application = buildApplication(VALID_AMOUNT, VALID_TERM_DAYS, VALID_AGE);
            when(applicationService.getApplicationById(APPLICATION_ID)).thenReturn(application);

            ScoringResult result = scoringService.scoreApplication(APPLICATION_ID);

            assertEquals(new ScoringResult(true, EMPTY_REASON), result);
        }

        @Test
        void shouldApproveWhenValuesMatchLowerBounds() {
            ApplicationCacheDto application = buildApplication(MIN_AMOUNT, MIN_TERM_DAYS, MIN_AGE);
            when(applicationService.getApplicationById(APPLICATION_ID)).thenReturn(application);

            ScoringResult result = scoringService.scoreApplication(APPLICATION_ID);

            assertEquals(new ScoringResult(true, EMPTY_REASON), result);
        }

        @Test
        void shouldApproveWhenValuesMatchUpperBounds() {
            ApplicationCacheDto application = buildApplication(MAX_AMOUNT, MAX_TERM_DAYS, MAX_AGE);
            when(applicationService.getApplicationById(APPLICATION_ID)).thenReturn(application);

            ScoringResult result = scoringService.scoreApplication(APPLICATION_ID);

            assertEquals(new ScoringResult(true, EMPTY_REASON), result);
        }

        @Test
        void shouldDeclineWhenAmountIsBelowMinimum() {
            ApplicationCacheDto application = buildApplication(BELOW_MIN_AMOUNT, VALID_TERM_DAYS, VALID_AGE);
            when(applicationService.getApplicationById(APPLICATION_ID)).thenReturn(application);

            ScoringResult result = scoringService.scoreApplication(APPLICATION_ID);

            assertEquals(new ScoringResult(false, INVALID_AMOUNT_REASON), result);
        }

        @Test
        void shouldDeclineWhenAmountExceedsMaximum() {
            ApplicationCacheDto application = buildApplication(ABOVE_MAX_AMOUNT, VALID_TERM_DAYS, VALID_AGE);
            when(applicationService.getApplicationById(APPLICATION_ID)).thenReturn(application);

            ScoringResult result = scoringService.scoreApplication(APPLICATION_ID);

            assertEquals(new ScoringResult(false, INVALID_AMOUNT_REASON), result);
        }

        @Test
        void shouldDeclineWhenTermIsBelowMinimum() {
            ApplicationCacheDto application = buildApplication(VALID_AMOUNT, BELOW_MIN_TERM_DAYS, VALID_AGE);
            when(applicationService.getApplicationById(APPLICATION_ID)).thenReturn(application);

            ScoringResult result = scoringService.scoreApplication(APPLICATION_ID);

            assertEquals(new ScoringResult(false, INVALID_TERM_REASON), result);
        }

        @Test
        void shouldDeclineWhenTermExceedsMaximum() {
            ApplicationCacheDto application = buildApplication(VALID_AMOUNT, ABOVE_MAX_TERM_DAYS, VALID_AGE);
            when(applicationService.getApplicationById(APPLICATION_ID)).thenReturn(application);

            ScoringResult result = scoringService.scoreApplication(APPLICATION_ID);

            assertEquals(new ScoringResult(false, INVALID_TERM_REASON), result);
        }

        @Test
        void shouldDeclineWhenAgeIsBelowMinimum() {
            ApplicationCacheDto application = buildApplication(VALID_AMOUNT, VALID_TERM_DAYS, BELOW_MIN_AGE);
            when(applicationService.getApplicationById(APPLICATION_ID)).thenReturn(application);

            ScoringResult result = scoringService.scoreApplication(APPLICATION_ID);

            assertEquals(new ScoringResult(false, INVALID_AGE_REASON), result);
        }

        @Test
        void shouldDeclineWhenAgeExceedsMaximum() {
            ApplicationCacheDto application = buildApplication(VALID_AMOUNT, VALID_TERM_DAYS, ABOVE_MAX_AGE);
            when(applicationService.getApplicationById(APPLICATION_ID)).thenReturn(application);

            ScoringResult result = scoringService.scoreApplication(APPLICATION_ID);

            assertEquals(new ScoringResult(false, INVALID_AGE_REASON), result);
        }

        @Test
        void shouldPropagateExceptionWhenApplicationDoesNotExist() {
            when(applicationService.getApplicationById(APPLICATION_ID))
                    .thenThrow(new ApplicationNotFoundException(APPLICATION_NOT_FOUND_MESSAGE));

            assertThrows(ApplicationNotFoundException.class, () -> scoringService.scoreApplication(APPLICATION_ID));
        }

        private ApplicationCacheDto buildApplication(int amount, int termDays, int age) {
            String birthday = LocalDate.now().minusYears(age).toString();
            return new ApplicationCacheDto(APPLICATION_ID, USER_ID, amount, termDays, birthday, APPLICATION_STATUS);
        }
    }
}
