package com.example.scoring_service.dto;

import com.example.scoring_service.enums.DecisionStatus;

public record ScoringDecision(int applicationId, DecisionStatus status, String reason) {}
