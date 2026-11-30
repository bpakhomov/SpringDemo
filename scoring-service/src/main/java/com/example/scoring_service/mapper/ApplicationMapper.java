package com.example.scoring_service.mapper;

import com.example.scoring_service.dto.cache.ApplicationCacheDto;
import com.example.scoring_service.entity.Application;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ApplicationMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "termDays", source = "termMonths")
    @Mapping(target = "birthday", source = "user.birthday", dateFormat =
            "yyyy-MM-dd")
    ApplicationCacheDto toCacheDto(Application application);

}
