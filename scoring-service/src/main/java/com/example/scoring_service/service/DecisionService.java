package com.example.scoring_service.service;

import com.example.scoring_service.dao.DecisionDao;
import com.example.scoring_service.dto.ScoringDecision;
import com.example.scoring_service.entity.Application;
import com.example.scoring_service.entity.Decision;
import com.example.scoring_service.enums.ApplicationStatus;
import com.example.scoring_service.enums.DecisionStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service("ScoringDecisionService")
public class DecisionService {

    private static final Map<DecisionStatus, ApplicationStatus> APPLICATION_STATUS_BY_DECISION = Map.of(
            DecisionStatus.ACCEPTED, ApplicationStatus.ACCEPTED,
            DecisionStatus.DECLINED, ApplicationStatus.DECLINED
    );

    private final DecisionDao decisionDao;
    private final ApplicationService applicationService;

    public DecisionService(DecisionDao decisionDao, ApplicationService applicationService) {
        this.decisionDao = decisionDao;
        this.applicationService = applicationService;
    }

    @Transactional(readOnly = true)
    public boolean hasDecisionForApplication(int applicationId) {
        return decisionDao.existsByApplicationId(applicationId);
    }

    @Transactional
    public void saveDecision(ScoringDecision scoringDecision) {
        Application lockedApplication = applicationService.lockApplicationById(scoringDecision.applicationId());
        if (decisionDao.existsByApplicationId(scoringDecision.applicationId())) {
            return;
        }
        decisionDao.save(buildDecision(lockedApplication, scoringDecision));
        applicationService.updateApplicationStatus(
                scoringDecision.applicationId(),
                APPLICATION_STATUS_BY_DECISION.get(scoringDecision.status())
        );
    }

    private Decision buildDecision(Application application, ScoringDecision scoringDecision) {
        Decision decision = new Decision();
        decision.setApplication(application);
        decision.setDecidedAt(LocalDateTime.now());
        decision.setReason(scoringDecision.reason());
        decision.setStatus(scoringDecision.status());
        return decision;
    }
}
