package com.example.scoring_service.delegate;

import com.example.scoring_service.service.ApplicationService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("findStuckApplicationsDelegate")
public class FindStuckApplicationsDelegate implements JavaDelegate {

    private static final String APPLICATION_IDS_VARIABLE = "applicationIds";

    private final ApplicationService applicationService;
    private final int minAgeMinutes;
    private final int batchSize;

    public FindStuckApplicationsDelegate(
            ApplicationService applicationService,
            @Value("${scoring.stuck-applications.min-age-minutes}") int minAgeMinutes,
            @Value("${scoring.stuck-applications.batch-size}") int batchSize
    ) {
        this.applicationService = applicationService;
        this.minAgeMinutes = minAgeMinutes;
        this.batchSize = batchSize;
    }

    @Override
    public void execute(DelegateExecution execution) {
        List<Integer> applicationIds = applicationService.findStuckApplicationIds(minAgeMinutes, batchSize);
        execution.setVariable(APPLICATION_IDS_VARIABLE, applicationIds);
    }
}
