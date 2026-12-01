package com.example.scoring_service.service;

import com.example.scoring_service.dao.DecisionDao;
import com.example.scoring_service.entity.Application;
import com.example.scoring_service.entity.Decision;
import com.example.scoring_service.enums.ApplicationStatus;
import com.example.scoring_service.enums.DecisionStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service("ScoringDecisionService")
public class DecisionService {
    private final DecisionDao decisionDao;
    private final ApplicationService applicationService;

    public DecisionService(DecisionDao decisionDao, ApplicationService applicationService) {
        this.decisionDao = decisionDao;
        this.applicationService = applicationService;
    }

    @Transactional
    public void saveDecision(int applicationId, ScoringService.ScoringResult scoringResult) {
        Decision decision = new Decision();
        Application applicationRef = applicationService.getApplicationReference(applicationId);

        decision.setApplication(applicationRef);
        decision.setDecidedAt(LocalDateTime.now());
        decision.setReason(scoringResult.reason());
        decision.setStatus(scoringResult.approved() ? DecisionStatus.ACCEPTED : DecisionStatus.DECLINED);

        decisionDao.save(decision);
        applicationService.updateApplicationStatus(
                applicationId,
                scoringResult.approved() ? ApplicationStatus.ACCEPTED : ApplicationStatus.DECLINED
        );
    }
}
