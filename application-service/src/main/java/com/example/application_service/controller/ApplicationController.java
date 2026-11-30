package com.example.application_service.controller;

import com.example.application_service.dto.request.ApplicationRequestDto;
import com.example.application_service.dto.response.ApplicationResponseDto;
import com.example.application_service.dto.response.ListResponseDto;
import com.example.application_service.entity.Application;
import com.example.application_service.service.ApplicationService;
import com.example.application_service.service.security.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
@Tag(description = "Операции с заявками", name = "Заявки")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final AuthService authService;

    @Autowired
    public ApplicationController(ApplicationService applicationService, AuthService authService) {
        this.applicationService = applicationService;
        this.authService = authService;
    }

    @GetMapping("/findByUser")
    @Operation(summary = "Получение всех заявок пользователя")
    public ResponseEntity<ListResponseDto<ApplicationResponseDto>> getUsersApplications() {
        ListResponseDto<ApplicationResponseDto> applications = applicationService.getApplicationsByUser(
                authService.getCurrentUser().getId()
        );

        return ResponseEntity.ok(applications);
    }

    @GetMapping
    @Operation(summary = "Получение заявок пользователя")
    public ResponseEntity<ListResponseDto<ApplicationResponseDto>> getApplications (
            @RequestParam(value = "offset", defaultValue = "0") int offset,
            @RequestParam(value = "limit", defaultValue = "20") int limit
    ) {
        ListResponseDto<ApplicationResponseDto> usersApplications = applicationService.getAllApplications(limit, offset);

        return ResponseEntity.ok(usersApplications);
    }

    @GetMapping("/accepted")
    @Operation(summary = "Получение списка одобренных заявок")
    public ResponseEntity<ListResponseDto<ApplicationResponseDto>> getAllAcceptedApplications() {
        ListResponseDto<ApplicationResponseDto> acceptedApplications = applicationService.getAcceptedApplicationsByUser(
                authService.getCurrentUser().getId()
        );

        return ResponseEntity.ok(acceptedApplications);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Создание новой заявки на кредит")
    public ResponseEntity<Integer> createApplication(
            @ModelAttribute ApplicationRequestDto requestDto
    ) {
        requestDto.setUserId(authService.getCurrentUser().getId());

        Application newApplication = applicationService.createApplication(requestDto);

        if (newApplication == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }



        return ResponseEntity.status(HttpStatus.CREATED).body(newApplication.getId());
    }

}
