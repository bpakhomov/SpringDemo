package com.example.scoring_service.service;

import com.example.scoring_service.dao.ApplicationDao;
import org.springframework.stereotype.Service;

@Service
public class ScoringService {
    private final ApplicationDao applicationDao;

    public ScoringService(ApplicationDao applicationDao) {
        this.applicationDao = applicationDao;
    }


}
