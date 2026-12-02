package com.example.application_service.cache;

import com.example.application_service.dao.RoleDao;
import com.example.application_service.dao.UserDao;
import com.example.application_service.dto.response.UserResponseDto;
import com.example.application_service.entity.Role;
import com.example.application_service.entity.User;
import com.example.application_service.enums.Roles;
import com.example.application_service.mapper.UserMapper;
import com.example.application_service.service.UserService;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(classes = {
        UserCacheIntegrationTest.CacheTestConfig.class,
        UserService.class
})
class UserCacheIntegrationTest {

    private static final String USERS_BY_ID_CACHE = "users:byId";
    private static final String USERS_BY_USERNAME_CACHE = "users:byUsername";
    private static final int USER_ID = 7;
    private static final String USERNAME = "ivanov";

    @Autowired
    private UserService userService;

    @Autowired
    private CacheManager cacheManager;

    @MockitoBean
    private UserDao userDao;

    @MockitoBean
    private UserMapper userMapper;

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private RoleDao roleDao;

    @MockitoBean
    private StorageService storageService;

    @BeforeEach
    void clearCaches() {
        requireCache(USERS_BY_ID_CACHE).clear();
        requireCache(USERS_BY_USERNAME_CACHE).clear();
    }

    @Nested
    class GetUserByIdTests {

        @Test
        void shouldReturnCachedDtoOnSecondCall() {
            UserResponseDto expectedDto = buildUserDto(Roles.USER);
            stubUserById(expectedDto);

            userService.getUserById(USER_ID);
            UserResponseDto actualDto = userService.getUserById(USER_ID);

            assertEquals(expectedDto, actualDto);
        }

        @Test
        void shouldQueryDaoOnlyOnceWhenUserIsCachedById() {
            stubUserById(buildUserDto(Roles.USER));

            userService.getUserById(USER_ID);
            userService.getUserById(USER_ID);

            verify(userDao, times(1)).getUserById(USER_ID);
        }
    }

    @Nested
    class GetUserByUsernameTests {

        @Test
        void shouldReturnCachedDtoOnSecondCall() {
            UserResponseDto expectedDto = buildUserDto(Roles.USER);
            stubUserByUsername(expectedDto);

            userService.getUserByUsername(USERNAME);
            UserResponseDto actualDto = userService.getUserByUsername(USERNAME);

            assertEquals(expectedDto, actualDto);
        }

        @Test
        void shouldQueryDaoOnlyOnceWhenUserIsCachedByUsername() {
            stubUserByUsername(buildUserDto(Roles.USER));

            userService.getUserByUsername(USERNAME);
            userService.getUserByUsername(USERNAME);

            verify(userDao, times(1)).getUserByUsername(USERNAME);
        }
    }

    @Nested
    class GiveRootTests {

        @Test
        void shouldUpdateByIdCacheWhenRootIsGranted() {
            UserResponseDto adminDto = buildUserDto(Roles.ADMIN);
            stubGetByIdThenGiveRoot(buildUserDto(Roles.USER), adminDto);

            userService.getUserById(USER_ID);
            userService.giveRoot(USER_ID);
            UserResponseDto actualDto = userService.getUserById(USER_ID);

            assertEquals(adminDto, actualDto);
        }

        @Test
        void shouldAvoidDaoReadByIdAfterGiveRootUpdatesCache() {
            stubGetByIdThenGiveRoot(buildUserDto(Roles.USER), buildUserDto(Roles.ADMIN));

            userService.getUserById(USER_ID);
            userService.giveRoot(USER_ID);
            userService.getUserById(USER_ID);

            verify(userDao, times(2)).getUserById(USER_ID);
        }

        @Test
        void shouldUpdateByUsernameCacheWhenRootIsGranted() {
            UserResponseDto adminDto = buildUserDto(Roles.ADMIN);
            stubGetByUsernameThenGiveRoot(buildUserDto(Roles.USER), adminDto);

            userService.getUserByUsername(USERNAME);
            userService.giveRoot(USER_ID);
            UserResponseDto actualDto = userService.getUserByUsername(USERNAME);

            assertEquals(adminDto, actualDto);
        }

        @Test
        void shouldAvoidDaoReadByUsernameAfterGiveRootUpdatesCache() {
            stubGetByUsernameThenGiveRoot(buildUserDto(Roles.USER), buildUserDto(Roles.ADMIN));

            userService.getUserByUsername(USERNAME);
            userService.giveRoot(USER_ID);
            userService.getUserByUsername(USERNAME);

            verify(userDao, times(1)).getUserByUsername(USERNAME);
        }
    }

    private Cache requireCache(String cacheName) {
        return Objects.requireNonNull(cacheManager.getCache(cacheName));
    }

    private void stubUserById(UserResponseDto dto) {
        User user = new User();
        when(userDao.getUserById(USER_ID)).thenReturn(user);
        when(userMapper.toResponseDto(user)).thenReturn(dto);
    }

    private void stubUserByUsername(UserResponseDto dto) {
        User user = new User();
        when(userDao.getUserByUsername(USERNAME)).thenReturn(user);
        when(userMapper.toResponseDto(user)).thenReturn(dto);
    }

    private void stubGetByIdThenGiveRoot(UserResponseDto initialDto, UserResponseDto adminDto) {
        User initialUser = new User();
        User adminUser = new User();
        when(userDao.getUserById(USER_ID)).thenReturn(initialUser, adminUser);
        when(userMapper.toResponseDto(initialUser)).thenReturn(initialDto);
        when(userMapper.toResponseDto(adminUser)).thenReturn(adminDto);
    }

    private void stubGetByUsernameThenGiveRoot(UserResponseDto initialDto, UserResponseDto adminDto) {
        User initialUser = new User();
        User adminUser = new User();
        when(userDao.getUserByUsername(USERNAME)).thenReturn(initialUser);
        when(userDao.getUserById(USER_ID)).thenReturn(adminUser);
        when(userMapper.toResponseDto(initialUser)).thenReturn(initialDto);
        when(userMapper.toResponseDto(adminUser)).thenReturn(adminDto);
    }

    private UserResponseDto buildUserDto(Roles role) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(USER_ID);
        dto.setUsername(USERNAME);
        dto.setRole(new Role(role));
        return dto;
    }

    @Configuration
    @EnableCaching
    static class CacheTestConfig {

        @Bean
        CacheManager cacheManager() {
            ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager(
                    USERS_BY_ID_CACHE,
                    USERS_BY_USERNAME_CACHE
            );
            cacheManager.setAllowNullValues(false);
            return cacheManager;
        }
    }
}
