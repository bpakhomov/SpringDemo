package com.example.scoring_service.service;

import com.example.scoring_service.dao.ApplicationDao;
import com.example.scoring_service.dto.cache.ApplicationCacheDto;
import com.example.scoring_service.entity.Application;
import com.example.scoring_service.enums.ApplicationStatus;
import com.example.scoring_service.exception.ApplicationNotFoundException;
import com.example.scoring_service.mapper.ApplicationMapper;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ApplicationService {

    private static final String APPLICATION_NOT_FOUND_MESSAGE_PREFIX = "Application not found: ";

    private final ApplicationDao applicationDao;
    private final ApplicationMapper applicationMapper;

    public ApplicationService(ApplicationDao applicationDao, ApplicationMapper applicationMapper) {
        this.applicationDao = applicationDao;
        this.applicationMapper = applicationMapper;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "applications", key = "#applicationId")
    public ApplicationCacheDto getApplicationById(int applicationId) {
        Application application = requireApplication(applicationDao.findById(applicationId), applicationId);
        return applicationMapper.toCacheDto(application);
    }

    @Transactional
    public Application lockApplicationById(int applicationId) {
        return requireApplication(applicationDao.findByIdForUpdate(applicationId), applicationId);
    }

    @Transactional
    @CachePut(cacheNames = "applications", key = "#applicationId")
    public ApplicationCacheDto updateApplicationStatus(int applicationId, ApplicationStatus status) {
        Application application = requireApplication(applicationDao.findById(applicationId), applicationId);
        application.setStatus(status);
        return applicationMapper.toCacheDto(application);
    }

    @Transactional(readOnly = true)
    public List<Integer> findStuckApplicationIds(int minAgeMinutes, int batchSize) {
        LocalDateTime createdBefore = LocalDateTime.now().minusMinutes(minAgeMinutes);
        return new ArrayList<>(applicationDao.findStuckApplicationIds(createdBefore, batchSize));
    }

    private Application requireApplication(Optional<Application> application, int applicationId) {
        return application.orElseThrow(
                () -> new ApplicationNotFoundException(APPLICATION_NOT_FOUND_MESSAGE_PREFIX + applicationId)
        );
    }
}
