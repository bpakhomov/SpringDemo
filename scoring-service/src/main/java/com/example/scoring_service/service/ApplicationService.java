package com.example.scoring_service.service;

import com.example.scoring_service.dao.ApplicationDao;
import com.example.scoring_service.dto.cache.ApplicationCacheDto;
import com.example.scoring_service.entity.Application;
import com.example.scoring_service.mapper.ApplicationMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ApplicationService {
    private final ApplicationDao applicationDao;
    private final ApplicationMapper applicationMapper;

    public ApplicationService(ApplicationDao applicationDao, ApplicationMapper applicationMapper) {
        this.applicationDao = applicationDao;
        this.applicationMapper = applicationMapper;
    }

    @Cacheable(value = "applications", key = "#applicationId")
    public ApplicationCacheDto getApplicationById(int applicationId) {
        Optional<Application> application = applicationDao.findById(applicationId);
        if (application.isEmpty()) {
            throw new IllegalArgumentException("Application not found");
        }
        return applicationMapper.toCacheDto(application.get());
    }
}
