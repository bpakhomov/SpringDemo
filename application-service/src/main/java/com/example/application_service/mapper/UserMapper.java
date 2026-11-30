package com.example.application_service.mapper;

import com.example.application_service.dto.request.UserRequestDto;
import com.example.application_service.dto.response.UserResponseDto;
import com.example.application_service.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ApplicationMapper.class})
public interface UserMapper {

    @Mapping(target = "id", source = "id")
    @Mapping(target = "passportPhotoPath", expression = "java(\"/api/users/\" + user.getId() + \"/documents/passport\")")
    @Mapping(target = "registrationPhotoPath", expression = "java(\"/api/users/\" + user.getId() + \"/documents/registration\")")
    @Mapping(target = "userPhotoPath", expression = "java(\"/api/users/\" + user.getId() + \"/documents/avatar\")")
    UserResponseDto toResponseDto(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "applications", ignore = true)
    User toEntityFromRequest(UserRequestDto user);
}