package com.example.application_service.controller;

import com.example.application_service.dto.request.AuthRequestDto;
import com.example.application_service.dto.response.AuthResponseDto;
import com.example.application_service.service.security.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Аутентификация", description = "Выдача JWT-токена")
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/token")
    @Operation(summary = "Получение JWT-токена по логину и паролю")
    public ResponseEntity<AuthResponseDto> login(@RequestBody AuthRequestDto authRequest) {
        return ResponseEntity.ok(authService.authenticate(authRequest));
    }

    @GetMapping("/logout")
    @Operation(summary = "Проверка текущих учётных данных")
    public ResponseEntity<HttpStatus> logout() {
        System.out.println(authService.getCredentials());
        return ResponseEntity.status(HttpStatus.OK).build();
    }

}
