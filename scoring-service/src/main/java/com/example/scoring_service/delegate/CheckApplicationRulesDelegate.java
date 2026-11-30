package com.example.scoring_service.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("checkApplicationRulesDelegate")
public class CheckApplicationRulesDelegate implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) throws Exception {

        return;
    }
}
