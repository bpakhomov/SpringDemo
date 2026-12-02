package com.example.scoring_service.cache;

import com.example.scoring_service.dao.ApplicationDao;
import com.example.scoring_service.dao.DecisionDao;
import com.example.scoring_service.dto.ApplicationScoringData;
import com.example.scoring_service.dto.ScoringDecision;
import com.example.scoring_service.dto.cache.ApplicationCacheDto;
import com.example.scoring_service.entity.Application;
import com.example.scoring_service.enums.ApplicationStatus;
import com.example.scoring_service.enums.DecisionStatus;
import com.example.scoring_service.exception.ApplicationNotFoundException;
import com.example.scoring_service.mapper.ApplicationMapper;
import com.example.scoring_service.service.ApplicationService;
import com.example.scoring_service.service.DecisionService;
import com.example.scoring_service.service.ScoringService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.Objects;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(classes = {
        ApplicationCacheIntegrationTest.CacheTestConfig.class,
        ApplicationService.class,
        ScoringService.class,
        DecisionService.class
})
class ApplicationCacheIntegrationTest {

    private static final String APPLICATIONS_CACHE = "applications";
    private static final int APPLICATION_ID = 15;
    private static final int USER_ID = 3;
    private static final int AMOUNT = 10000;
    private static final int TERM_DAYS = 10;
    private static final String BIRTHDAY = "1995-05-10";
    private static final String EMPTY_REASON = "";

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private ScoringService scoringService;

    @Autowired
    private DecisionService decisionService;

    @Autowired
    private CacheManager cacheManager;

    @MockitoBean
    private ApplicationDao applicationDao;

    @MockitoBean
    private DecisionDao decisionDao;

    @MockitoBean
    private ApplicationMapper applicationMapper;

    @BeforeEach
    void clearCache() {
        requireApplicationsCache().clear();
    }

    @Nested
    class GetApplicationByIdTests {

        @Test
        void shouldReturnCachedDtoOnSecondCall() {
            ApplicationCacheDto expectedDto = buildCacheDto(ApplicationStatus.IN_PROGRESS);
            stubExistingApplication(expectedDto);

            applicationService.getApplicationById(APPLICATION_ID);
            ApplicationCacheDto actualDto = applicationService.getApplicationById(APPLICATION_ID);

            assertEquals(expectedDto, actualDto);
        }

        @Test
        void shouldQueryDaoOnlyOnceWhenApplicationIsCached() {
            stubExistingApplication(buildCacheDto(ApplicationStatus.IN_PROGRESS));

            applicationService.getApplicationById(APPLICATION_ID);
            applicationService.getApplicationById(APPLICATION_ID);

            verify(applicationDao, times(1)).findById(APPLICATION_ID);
        }

        @Test
        void shouldNotPopulateCacheWhenApplicationNotFound() {
            when(applicationDao.findById(APPLICATION_ID)).thenReturn(Optional.empty());

            invokeGetApplicationIgnoringNotFound();

            assertNull(requireApplicationsCache().get(APPLICATION_ID));
        }
    }

    @Nested
    class UpdateApplicationStatusTests {

        @Test
        void shouldUpdateCachedStatusOnUpdateApplicationStatus() {
            ApplicationCacheDto acceptedDto = buildCacheDto(ApplicationStatus.ACCEPTED);
            stubStatusTransition(buildCacheDto(ApplicationStatus.IN_PROGRESS), acceptedDto);

            applicationService.getApplicationById(APPLICATION_ID);
            applicationService.updateApplicationStatus(APPLICATION_ID, ApplicationStatus.ACCEPTED);
            ApplicationCacheDto actualDto = applicationService.getApplicationById(APPLICATION_ID);

            assertEquals(acceptedDto, actualDto);
        }

        @Test
        void shouldAvoidExtraDaoReadAfterCachePutUpdatesStatus() {
            stubStatusTransition(
                    buildCacheDto(ApplicationStatus.IN_PROGRESS),
                    buildCacheDto(ApplicationStatus.ACCEPTED)
            );

            applicationService.getApplicationById(APPLICATION_ID);
            applicationService.updateApplicationStatus(APPLICATION_ID, ApplicationStatus.ACCEPTED);
            applicationService.getApplicationById(APPLICATION_ID);

            verify(applicationDao, times(2)).findById(APPLICATION_ID);
        }

        @Test
        void shouldNotPopulateCacheWhenUpdateTargetNotFound() {
            when(applicationDao.findById(APPLICATION_ID)).thenReturn(Optional.empty());

            invokeUpdateStatusIgnoringNotFound();

            assertNull(requireApplicationsCache().get(APPLICATION_ID));
        }
    }

    @Nested
    class ScoringWorkflowCacheTests {

        @Test
        void shouldSeeUpdatedStatusInScoringServiceAfterSaveDecision() {
            stubSaveDecisionFlow();

            applicationService.getApplicationById(APPLICATION_ID);
            decisionService.saveDecision(new ScoringDecision(APPLICATION_ID, DecisionStatus.ACCEPTED, EMPTY_REASON));
            ApplicationScoringData scoringData = scoringService.loadScoringData(APPLICATION_ID);

            assertTrue(scoringData.alreadyDecided());
        }

        @Test
        void shouldReadUpdatedApplicationFromCacheWithoutExtraDaoQuery() {
            stubSaveDecisionFlow();

            applicationService.getApplicationById(APPLICATION_ID);
            decisionService.saveDecision(new ScoringDecision(APPLICATION_ID, DecisionStatus.ACCEPTED, EMPTY_REASON));
            scoringService.loadScoringData(APPLICATION_ID);

            verify(applicationDao, times(2)).findById(APPLICATION_ID);
        }
    }

    private Cache requireApplicationsCache() {
        return Objects.requireNonNull(cacheManager.getCache(APPLICATIONS_CACHE));
    }

    private void invokeGetApplicationIgnoringNotFound() {
        try {
            applicationService.getApplicationById(APPLICATION_ID);
        } catch (ApplicationNotFoundException ignored) {
        }
    }

    private void invokeUpdateStatusIgnoringNotFound() {
        try {
            applicationService.updateApplicationStatus(APPLICATION_ID, ApplicationStatus.ACCEPTED);
        } catch (ApplicationNotFoundException ignored) {
        }
    }

    private void stubExistingApplication(ApplicationCacheDto expectedDto) {
        Application application = new Application();
        when(applicationDao.findById(APPLICATION_ID)).thenReturn(Optional.of(application));
        when(applicationMapper.toCacheDto(application)).thenReturn(expectedDto);
    }

    private Application stubStatusTransition(ApplicationCacheDto firstDto, ApplicationCacheDto updatedDto) {
        Application application = new Application();
        when(applicationDao.findById(APPLICATION_ID)).thenReturn(Optional.of(application));
        when(applicationMapper.toCacheDto(application)).thenReturn(firstDto, updatedDto);
        return application;
    }

    private void stubSaveDecisionFlow() {
        Application application = stubStatusTransition(
                buildCacheDto(ApplicationStatus.IN_PROGRESS),
                buildCacheDto(ApplicationStatus.ACCEPTED)
        );
        when(applicationDao.findByIdForUpdate(APPLICATION_ID)).thenReturn(Optional.of(application));
        when(decisionDao.existsByApplicationId(APPLICATION_ID)).thenReturn(false);
    }

    private ApplicationCacheDto buildCacheDto(ApplicationStatus status) {
        return new ApplicationCacheDto(
                APPLICATION_ID, USER_ID, AMOUNT, TERM_DAYS, BIRTHDAY, status.name()
        );
    }

    @Configuration
    @EnableCaching
    static class CacheTestConfig {

        @Bean
        CacheManager cacheManager() {
            ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager(APPLICATIONS_CACHE);
            cacheManager.setAllowNullValues(false);
            return cacheManager;
        }
    }
}
