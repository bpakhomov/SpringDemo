package com.example.application_service.cache;

import com.example.application_service.dao.ApplicationDao;
import com.example.application_service.dao.UserDao;
import com.example.application_service.dto.cache.ApplicationCacheDto;
import com.example.application_service.dto.request.ApplicationRequestDto;
import com.example.application_service.entity.Application;
import com.example.application_service.entity.User;
import com.example.application_service.exception.ApplicationNotFoundException;
import com.example.application_service.mapper.ApplicationMapper;
import com.example.application_service.service.ApplicationService;
import com.example.application_service.service.storage.StorageService;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(classes = {
        ApplicationCacheIntegrationTest.CacheTestConfig.class,
        ApplicationService.class
})
class ApplicationCacheIntegrationTest {

    private static final String APPLICATIONS_CACHE = "applications";
    private static final int USER_ID = 1;
    private static final int APPLICATION_ID = 10;
    private static final int AMOUNT = 15000;
    private static final int TERM_DAYS = 14;
    private static final String BIRTHDAY = "1995-05-10";
    private static final String STATUS_IN_PROGRESS = "IN_PROGRESS";

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private CacheManager cacheManager;

    @MockitoBean
    private ApplicationDao applicationDao;

    @MockitoBean
    private UserDao userDao;

    @MockitoBean
    private ApplicationMapper applicationMapper;

    @MockitoBean
    private StorageService storageService;

    @BeforeEach
    void clearCache() {
        requireApplicationsCache().clear();
    }

    @Nested
    class GetApplicationByIdTests {

        @Test
        void shouldReturnCachedDtoOnSecondCall() {
            ApplicationCacheDto expectedDto = buildCacheDto();
            stubExistingApplication(expectedDto);

            applicationService.getApplicationById(APPLICATION_ID);
            ApplicationCacheDto actualDto = applicationService.getApplicationById(APPLICATION_ID);

            assertEquals(expectedDto, actualDto);
        }

        @Test
        void shouldQueryDaoOnlyOnceWhenApplicationIsCached() {
            stubExistingApplication(buildCacheDto());

            applicationService.getApplicationById(APPLICATION_ID);
            applicationService.getApplicationById(APPLICATION_ID);

            verify(applicationDao, times(1)).getApplicationById(APPLICATION_ID);
        }

        @Test
        void shouldNotPopulateCacheWhenApplicationNotFound() {
            when(applicationDao.getApplicationById(APPLICATION_ID)).thenReturn(null);

            invokeGetApplicationIgnoringNotFound();

            assertNull(requireApplicationsCache().get(APPLICATION_ID));
        }
    }

    @Nested
    class CreateApplicationTests {

        @Test
        void shouldWarmCacheSoSubsequentReadReturnsCreatedDto() {
            ApplicationCacheDto expectedDto = buildCacheDto();
            ApplicationRequestDto requestDto = stubCreateApplication(expectedDto);

            applicationService.createApplication(requestDto);
            ApplicationCacheDto actualDto = applicationService.getApplicationById(APPLICATION_ID);

            assertEquals(expectedDto, actualDto);
        }

        @Test
        void shouldSkipDaoReadAfterCreateApplicationWarmsCache() {
            ApplicationRequestDto requestDto = stubCreateApplication(buildCacheDto());

            applicationService.createApplication(requestDto);
            applicationService.getApplicationById(APPLICATION_ID);

            verify(applicationDao, never()).getApplicationById(APPLICATION_ID);
        }

        @Test
        void shouldNotCacheWhenMapperReturnsNull() {
            ApplicationRequestDto requestDto = stubCreateApplication(null);

            applicationService.createApplication(requestDto);

            assertNull(requireApplicationsCache().get(APPLICATION_ID));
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

    private void stubExistingApplication(ApplicationCacheDto expectedDto) {
        Application application = new Application();
        when(applicationDao.getApplicationById(APPLICATION_ID)).thenReturn(application);
        when(applicationMapper.toCacheDto(application)).thenReturn(expectedDto);
    }

    private ApplicationRequestDto stubCreateApplication(ApplicationCacheDto cacheDto) {
        ApplicationRequestDto requestDto = new ApplicationRequestDto();
        requestDto.setUserId(USER_ID);
        requestDto.setAmount(AMOUNT);
        requestDto.setTermMonths(TERM_DAYS);
        User user = new User();
        Application application = new Application();
        when(userDao.getUserById(USER_ID)).thenReturn(user);
        when(applicationMapper.toEntityFromRequest(requestDto)).thenReturn(application);
        when(applicationMapper.toCacheDto(application)).thenReturn(cacheDto);
        return requestDto;
    }

    private ApplicationCacheDto buildCacheDto() {
        return new ApplicationCacheDto(
                APPLICATION_ID, USER_ID, AMOUNT, TERM_DAYS, BIRTHDAY, STATUS_IN_PROGRESS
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
