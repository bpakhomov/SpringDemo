package com.example.application_service.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Запрос на аутентификацию")
public class AuthRequestDto {

    @Schema(description = "Логин пользователя", example = "ivanov")
    private String username;

    @Schema(description = "Пароль", example = "secret123")
    private String password;

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

}
