package com.example.scoring_service.dto.cache;

public record ApplicationCacheDto(
        int id,
        int userId,
        int amount,
        int termDays,
        String birthday,
        String status
) {}
