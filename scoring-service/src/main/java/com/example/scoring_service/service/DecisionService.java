package com.example.scoring_service.service;

import com.example.scoring_service.dao.DecisionDao;
import org.springframework.stereotype.Service;

@Service
public class DecisionService {
    private final DecisionDao decisionDao;

    public DecisionService(DecisionDao decisionDao) {
        this.decisionDao = decisionDao;
    }


}
