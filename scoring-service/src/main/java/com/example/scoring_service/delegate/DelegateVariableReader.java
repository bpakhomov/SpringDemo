package com.example.scoring_service.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;

final class DelegateVariableReader {

    private static final String APPLICATION_ID_VARIABLE = "applicationId";
    private static final String INVALID_APPLICATION_ID_MESSAGE = "Missing or invalid applicationId";
    private static final String INVALID_VARIABLE_MESSAGE_PREFIX = "Missing or invalid variable: ";
    private static final String EMPTY_STRING = "";

    private DelegateVariableReader() {
    }

    static int extractApplicationId(DelegateExecution execution) {
        Object value = execution.getVariable(APPLICATION_ID_VARIABLE);
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new IllegalStateException(INVALID_APPLICATION_ID_MESSAGE);
    }

    static String extractRequiredString(DelegateExecution execution, String variableName) {
        Object value = execution.getVariable(variableName);
        if (value instanceof String text && !text.isBlank()) {
            return text;
        }
        throw new IllegalStateException(INVALID_VARIABLE_MESSAGE_PREFIX + variableName);
    }

    static String extractOptionalString(DelegateExecution execution, String variableName) {
        Object value = execution.getVariable(variableName);
        return value instanceof String text ? text : EMPTY_STRING;
    }
}
