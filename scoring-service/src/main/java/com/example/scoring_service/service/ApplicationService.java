package com.example.scoring_service.service;

import com.example.scoring_service.dao.ApplicationDao;
import com.example.scoring_service.dto.cache.ApplicationCacheDto;
import com.example.scoring_service.entity.Application;
import com.example.scoring_service.enums.ApplicationStatus;
import com.example.scoring_service.exception.ApplicationNotFoundException;
import com.example.scoring_service.mapper.ApplicationMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        Application application = applicationDao.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException(APPLICATION_NOT_FOUND_MESSAGE_PREFIX + applicationId));
        return applicationMapper.toCacheDto(application);
    }

    @Transactional
    @CacheEvict(cacheNames = "applications", key = "#applicationId")
    public void updateApplicationStatus(int applicationId, ApplicationStatus status) {
        applicationDao.updateStatus(applicationId, status);
    }

    @Transactional(readOnly = true)
    public Application getApplicationReference(int applicationId) {
        return applicationDao.getReferenceById(applicationId);
    }
}
