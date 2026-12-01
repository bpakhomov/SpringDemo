package com.example.application_service;

import com.example.application_service.dao.ApplicationDao;
import com.example.application_service.dao.UserDao;
import com.example.application_service.dto.cache.ApplicationCacheDto;
import com.example.application_service.dto.request.ApplicationRequestDto;
import com.example.application_service.dto.response.ApplicationResponseDto;
import com.example.application_service.entity.Application;
import com.example.application_service.entity.User;
import com.example.application_service.exception.ApplicationNotFoundException;
import com.example.application_service.exception.UserNotFoundException;
import com.example.application_service.mapper.ApplicationMapper;
import com.example.application_service.service.ApplicationService;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ApplicationServiceTest {

    @Mock
    private ApplicationDao applicationDao;

    @Mock
    private UserDao userDao;

    @Mock
    private ApplicationMapper applicationMapper;

    @InjectMocks
    private ApplicationService applicationService;

    @Test
    void getAllApplications_ShouldReturnMappedDtoList() {
        Application application = new Application();
        List<Application> mockApplications = Collections.singletonList(application);

        ApplicationResponseDto expectedDto = new ApplicationResponseDto();

        when(applicationDao.getAllApplications(1, 1)).thenReturn(mockApplications);
        when(applicationMapper.toResponseDto(application)).thenReturn(expectedDto);

        List<ApplicationResponseDto> result = applicationService.getAllApplications(1, 1).items;

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(expectedDto, result.get(0));

        verify(applicationDao, times(1)).getAllApplications(1, 1);
        verify(applicationMapper, times(1)).toResponseDto(application);
    }

    @Test
    void getApplicationsByUser_ShouldReturnMappedDtoList() {
        int userId = 1;
        Application application = new Application();
        List<Application> mockApplications = Collections.singletonList(application);

        ApplicationResponseDto expectedDto = new ApplicationResponseDto();

        when(applicationDao.getApplicationsByUser(userId)).thenReturn(mockApplications);
        when(applicationMapper.toResponseDto(application)).thenReturn(expectedDto);

        List<ApplicationResponseDto> result = applicationService.getApplicationsByUser(userId).items;

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(expectedDto, result.get(0));

        verify(applicationDao, times(1)).getApplicationsByUser(userId);
        verify(applicationMapper, times(1)).toResponseDto(application);
    }

    @Test
    void getAllAccepted_ShouldReturnMappedDtoList() {
        Application application = new Application();
        List<Application> mockApplications = Collections.singletonList(application);

        ApplicationResponseDto expectedDto = new ApplicationResponseDto();

        when(applicationDao.getAllAccepted()).thenReturn(mockApplications);
        when(applicationMapper.toResponseDto(application)).thenReturn(expectedDto);

        List<ApplicationResponseDto> result = applicationService.getAllAccepted().items;

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(expectedDto, result.get(0));

        verify(applicationDao, times(1)).getAllAccepted();
        verify(applicationMapper, times(1)).toResponseDto(application);
    }

    @Nested
    class CreateApplicationTests {

        private static final int USER_ID = 1;
        private static final int APPLICATION_ID = 10;
        private static final int AMOUNT = 15000;
        private static final int TERM_DAYS = 14;
        private static final String BIRTHDAY = "1995-05-10";
        private static final String STATUS = "IN_PROGRESS";

        @Test
        void shouldThrowWhenUserNotFound() {
            ApplicationRequestDto requestDto = buildRequest();
            when(userDao.getUserById(USER_ID)).thenReturn(null);

            assertThrows(UserNotFoundException.class, () -> applicationService.createApplication(requestDto));
        }

        @Test
        void shouldPersistAndReturnCacheDtoWhenUserExists() {
            ApplicationRequestDto requestDto = buildRequest();
            User user = new User();
            Application application = new Application();
            ApplicationCacheDto expectedDto = buildCacheDto();
            when(userDao.getUserById(USER_ID)).thenReturn(user);
            when(applicationMapper.toEntityFromRequest(requestDto)).thenReturn(application);
            when(applicationMapper.toCacheDto(application)).thenReturn(expectedDto);

            ApplicationCacheDto result = applicationService.createApplication(requestDto);

            assertEquals(expectedDto, result);
        }

        @Test
        void shouldAddApplicationToDaoWhenUserExists() {
            ApplicationRequestDto requestDto = buildRequest();
            User user = new User();
            Application application = new Application();
            when(userDao.getUserById(USER_ID)).thenReturn(user);
            when(applicationMapper.toEntityFromRequest(requestDto)).thenReturn(application);
            when(applicationMapper.toCacheDto(application)).thenReturn(buildCacheDto());

            applicationService.createApplication(requestDto);

            verify(applicationDao, times(1)).addApplication(application);
        }

        private ApplicationRequestDto buildRequest() {
            ApplicationRequestDto requestDto = new ApplicationRequestDto();
            requestDto.setUserId(USER_ID);
            requestDto.setAmount(AMOUNT);
            requestDto.setTermMonths(TERM_DAYS);
            return requestDto;
        }

        private ApplicationCacheDto buildCacheDto() {
            return new ApplicationCacheDto(APPLICATION_ID, USER_ID, AMOUNT, TERM_DAYS, BIRTHDAY, STATUS);
        }
    }

    @Nested
    class GetApplicationByIdTests {

        private static final int USER_ID = 1;
        private static final int APPLICATION_ID = 10;
        private static final int AMOUNT = 15000;
        private static final int TERM_DAYS = 14;
        private static final String BIRTHDAY = "1995-05-10";
        private static final String STATUS = "IN_PROGRESS";

        @Test
        void shouldReturnMappedCacheDtoWhenApplicationExists() {
            Application application = new Application();
            ApplicationCacheDto expectedDto = new ApplicationCacheDto(
                    APPLICATION_ID, USER_ID, AMOUNT, TERM_DAYS, BIRTHDAY, STATUS
            );
            when(applicationDao.getApplicationById(APPLICATION_ID)).thenReturn(application);
            when(applicationMapper.toCacheDto(application)).thenReturn(expectedDto);

            ApplicationCacheDto result = applicationService.getApplicationById(APPLICATION_ID);

            assertEquals(expectedDto, result);
        }

        @Test
        void shouldThrowWhenApplicationNotFound() {
            when(applicationDao.getApplicationById(APPLICATION_ID)).thenReturn(null);

            assertThrows(ApplicationNotFoundException.class, () -> applicationService.getApplicationById(APPLICATION_ID));
        }
    }
}
