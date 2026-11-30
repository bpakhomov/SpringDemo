package com.example.application_service.mapper;

import com.example.application_service.dto.cache.ApplicationCacheDto;
import com.example.application_service.dto.request.ApplicationRequestDto;
import com.example.application_service.dto.response.ApplicationResponseDto;
import com.example.application_service.entity.Application;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ApplicationMapper {

    @Mapping(target = "userId", source = "user.id")
    ApplicationResponseDto toResponseDto(Application application);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "photos", ignore = true)
    Application toEntityFromRequest(ApplicationRequestDto requestDto);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "termDays", source = "termMonths")
    @Mapping(target = "birthday", source = "user.birthday", dateFormat =
            "yyyy-MM-dd")
    ApplicationCacheDto toCacheDto(Application application);

}
