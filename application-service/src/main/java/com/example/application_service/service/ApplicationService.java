package com.example.application_service.service;

import com.example.application_service.dao.ApplicationDao;
import com.example.application_service.dao.UserDao;
import com.example.application_service.dto.cache.ApplicationCacheDto;
import com.example.application_service.dto.request.ApplicationRequestDto;
import com.example.application_service.dto.response.ApplicationResponseDto;
import com.example.application_service.dto.response.ListResponseDto;
import com.example.application_service.entity.Application;
import com.example.application_service.entity.Photo;
import com.example.application_service.entity.User;
import com.example.application_service.enums.ApplicationStatus;
import com.example.application_service.enums.PhotoType;
import com.example.application_service.exception.ApplicationNotFoundException;
import com.example.application_service.exception.UserNotFoundException;
import com.example.application_service.mapper.ApplicationMapper;
import com.example.application_service.service.storage.StorageService;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ApplicationService {

    private final ApplicationDao applicationDao;
    private final UserDao userDao;
    private final ApplicationMapper applicationMapper;
    private final StorageService storageService;

    public ApplicationService(
            ApplicationDao applicationDao, UserDao userDao, ApplicationMapper applicationMapper,
            StorageService storageService
    ) {
        this.applicationDao = applicationDao;
        this.userDao = userDao;
        this.applicationMapper = applicationMapper;
        this.storageService = storageService;
    }

    public ListResponseDto<ApplicationResponseDto> getAllApplications(int limit, int offset) {
        List<ApplicationResponseDto> applications = applicationDao.getAllApplications(limit, offset)
                .stream()
                .map(applicationMapper::toResponseDto)
                .collect(Collectors.toList());
        return new ListResponseDto<>(applications);
    }

    public List<InputStream> getApplicationFiles(int applicationId, PhotoType fileType) {
        Application application= applicationDao.getApplicationById(applicationId);

        List<InputStream> applicationsFiles = new ArrayList<>();

        for (Photo photo : application.getPhotos()) {
            storageService.getFile(photo.getPath());
        }

        return applicationsFiles;
    }

    public ListResponseDto<ApplicationResponseDto> getApplicationsByUser(int userId) {
        List<ApplicationResponseDto> applications = applicationDao.getApplicationsByUser(userId).stream()
                .map(applicationMapper::toResponseDto)
                .collect(Collectors.toList());

        return new ListResponseDto<>(applications);
    }

    public ListResponseDto<ApplicationResponseDto> getAcceptedApplicationsByUser(int userId) {
        List<Application> applications = applicationDao.getApplicationsByUser(userId);
        ArrayList<Application> acceptedApplications = new ArrayList<>();

        for (Application application : applications) {
            if (application.getStatus() == ApplicationStatus.ACCEPTED)
                acceptedApplications.add(application);
        }

        List<ApplicationResponseDto> acceptedApplicationDtos = acceptedApplications.stream()
                .map(applicationMapper::toResponseDto)
                .collect(Collectors.toList());

        return new ListResponseDto<>(acceptedApplicationDtos);
    }

    public ListResponseDto<ApplicationResponseDto> getAllAccepted() {
        List<ApplicationResponseDto> applications = applicationDao.getAllAccepted().stream()
                .map(applicationMapper::toResponseDto)
                .collect(Collectors.toList());

        return new ListResponseDto<>(applications);
    }

    @CachePut(value = "applications", key = "#result.id()", unless = "#result == null")
    @Transactional
    public ApplicationCacheDto createApplication(ApplicationRequestDto requestDto) {
        User user = userDao.getUserById(requestDto.getUserId());
        if (user == null) {
            throw new UserNotFoundException("User not found");
        }
        Application newApplication = applicationMapper.toEntityFromRequest(requestDto);
        newApplication.setUser(user);

        attachPhotoIfPresent(newApplication, user, requestDto.getPassportPhoto(), PhotoType.PASSPORT);
        attachPhotoIfPresent(newApplication, user, requestDto.getRegistrationPhoto(), PhotoType.REGISTRATION);
        attachPhotoIfPresent(newApplication, user, requestDto.getUserPhoto(), PhotoType.AVATAR);

        applicationDao.addApplication(newApplication);
        return applicationMapper.toCacheDto(newApplication);
    }

    private void attachPhotoIfPresent(Application application, User user, MultipartFile file, PhotoType photoType) {
        if (file == null || file.isEmpty()) {
            return;
        }
        Photo photo = new Photo(
                storageService.saveFile(file, photoType),
                photoType,
                storageService.getStorageType()
        );
        application.addPhoto(photo);
        user.addPhoto(photo);
    }

    @Cacheable(value = "applications", key = "#applicationId")
    public ApplicationCacheDto getApplicationById(int applicationId) {
        Application application = applicationDao.getApplicationById(applicationId);
        if (application == null) {
            throw new ApplicationNotFoundException("Application not found");
        }
        return applicationMapper.toCacheDto(application);
    }

}
