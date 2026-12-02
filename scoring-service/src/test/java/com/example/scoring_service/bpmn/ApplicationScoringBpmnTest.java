package com.example.scoring_service.bpmn;

import org.camunda.bpm.model.bpmn.Bpmn;
import org.camunda.bpm.model.bpmn.BpmnModelInstance;
import org.camunda.bpm.model.bpmn.instance.EndEvent;
import org.camunda.bpm.model.bpmn.instance.ExclusiveGateway;
import org.camunda.bpm.model.bpmn.instance.ServiceTask;
import org.junit.jupiter.api.Test;

import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ApplicationScoringBpmnTest {

    private static final String APPLICATION_SCORING_BPMN = "/application-scoring.bpmn";
    private static final String CHECK_DECISION_GATEWAY_ID = "Gateway_CheckDecisionExists";
    private static final String ALREADY_DECIDED_END_ID = "EndEvent_AlreadyDecided";
    private static final String DECLINE_TASK_ID = "Activity_Decline";
    private static final int EXPECTED_SERVICE_TASK_COUNT = 3;

    @Test
    void shouldBeValidBpmnModelWithDecisionCheckAndSingleDeclineTask() {
        InputStream stream = getClass().getResourceAsStream(APPLICATION_SCORING_BPMN);
        BpmnModelInstance model = Bpmn.readModelFromStream(stream);

        assertAll(
                () -> assertDoesNotThrow(() -> Bpmn.validateModel(model)),
                () -> assertNotNull(model.<ExclusiveGateway>getModelElementById(CHECK_DECISION_GATEWAY_ID)),
                () -> assertNotNull(model.<EndEvent>getModelElementById(ALREADY_DECIDED_END_ID)),
                () -> assertNotNull(model.<ServiceTask>getModelElementById(DECLINE_TASK_ID)),
                () -> assertEquals(EXPECTED_SERVICE_TASK_COUNT, model.getModelElementsByType(ServiceTask.class).size())
        );
    }
}
