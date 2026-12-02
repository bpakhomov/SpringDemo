package com.example.scoring_service.service;

import com.example.scoring_service.dao.ApplicationDao;
import com.example.scoring_service.mapper.ApplicationMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    private static final int FIRST_APPLICATION_ID = 10;
    private static final int SECOND_APPLICATION_ID = 20;
    private static final int MIN_AGE_MINUTES = 5;
    private static final int BATCH_SIZE = 100;

    @Mock
    private ApplicationDao applicationDao;

    @Mock
    private ApplicationMapper applicationMapper;

    private ApplicationService applicationService;

    @BeforeEach
    void setUp() {
        applicationService = new ApplicationService(applicationDao, applicationMapper);
    }

    @Nested
    class FindStuckApplicationIdsTests {

        @Test
        void shouldReturnApplicationIdsFromDao() {
            List<Integer> expectedIds = List.of(FIRST_APPLICATION_ID, SECOND_APPLICATION_ID);
            when(applicationDao.findStuckApplicationIds(any(LocalDateTime.class), eq(BATCH_SIZE)))
                    .thenReturn(expectedIds);

            List<Integer> actualIds = applicationService.findStuckApplicationIds(MIN_AGE_MINUTES, BATCH_SIZE);

            assertEquals(expectedIds, actualIds);
        }

        @Test
        void shouldPassBatchSizeToDao() {
            when(applicationDao.findStuckApplicationIds(any(LocalDateTime.class), anyInt())).thenReturn(List.of());

            applicationService.findStuckApplicationIds(MIN_AGE_MINUTES, BATCH_SIZE);

            verify(applicationDao).findStuckApplicationIds(any(LocalDateTime.class), eq(BATCH_SIZE));
        }

        @Test
        void shouldCalculateCreatedBeforeCutoffUsingMinAgeMinutes() {
            ArgumentCaptor<LocalDateTime> cutoffCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
            when(applicationDao.findStuckApplicationIds(any(LocalDateTime.class), eq(BATCH_SIZE)))
                    .thenReturn(List.of());
            LocalDateTime lowerBound = LocalDateTime.now().minusMinutes(MIN_AGE_MINUTES).minusSeconds(1);

            applicationService.findStuckApplicationIds(MIN_AGE_MINUTES, BATCH_SIZE);

            LocalDateTime upperBound = LocalDateTime.now().minusMinutes(MIN_AGE_MINUTES).plusSeconds(1);
            verify(applicationDao).findStuckApplicationIds(cutoffCaptor.capture(), eq(BATCH_SIZE));
            LocalDateTime actualCutoff = cutoffCaptor.getValue();
            assertTrue(!actualCutoff.isBefore(lowerBound) && !actualCutoff.isAfter(upperBound));
        }
    }
}
