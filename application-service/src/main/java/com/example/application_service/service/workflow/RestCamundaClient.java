package com.example.application_service.service.workflow;

import com.example.application_service.exception.WorkflowStartException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@Service
public class RestCamundaClient implements WorkflowClient {
    private static final String CAMUNDA_START_ERROR = "Camunda start error";

    private final String camundaProcessKey;
    private final RestClient client;

    public RestCamundaClient(
            @Value("${camunda.base-url}") String camundaBaseUrl,
            @Value("${camunda.process-key}") String camundaProcessKey
    ) {
        this.camundaProcessKey = camundaProcessKey;
        this.client = RestClient.builder().baseUrl(camundaBaseUrl).build();
    }


    @Override
    public void startDecisionProcess(int applicationId) {
        Map<String, Object> body = buildStartBody(applicationId);
        executeStartRequest(body);
    }

    private Map<String, Object> buildStartBody(int applicationId) {
        return Map.of(
                "variables", Map.of(
                        "applicationId", Map.of("value", applicationId, "type", "Integer")
                )
        );
    }

    private void executeStartRequest(Map<String, Object> body){
        try {
            client.post()
                    .uri("/process-definition/key/{key}/start", camundaProcessKey)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new WorkflowStartException(CAMUNDA_START_ERROR, e);
        }
    }
}
