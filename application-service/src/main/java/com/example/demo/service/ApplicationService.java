package com.example.demo.service;

import com.example.demo.dao.ApplicationDao;
import com.example.demo.dao.UserDao;
import com.example.demo.dto.request.ApplicationRequestDto;
import com.example.demo.dto.response.ApplicationResponseDto;
import com.example.demo.dto.response.ListResponseDto;
import com.example.demo.entity.Application;
import com.example.demo.entity.Photo;
import com.example.demo.entity.User;
import com.example.demo.enums.ApplicationStatus;
import com.example.demo.enums.PhotoType;
import com.example.demo.mapper.ApplicationMapper;
import com.example.demo.service.storage.StorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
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

    public Application createApplication(ApplicationRequestDto requestDto) {
        User user = userDao.getUserById(requestDto.getUserId());
        if (user == null || requestDto.getTermMonths() > 12 || requestDto.getTermMonths() < 1)
            return null;

        Application newApplication = applicationMapper.toEntityFromRequest(requestDto);
        newApplication.setUser(user);

        attachPhotoIfPresent(newApplication, user, requestDto.getPassportPhoto(), PhotoType.PASSPORT);
        attachPhotoIfPresent(newApplication, user, requestDto.getRegistrationPhoto(), PhotoType.REGISTRATION);
        attachPhotoIfPresent(newApplication, user, requestDto.getUserPhoto(), PhotoType.AVATAR);

        applicationDao.addApplication(newApplication);
        return newApplication;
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

    public ApplicationResponseDto getApplicationById(int appId) {
        Application application = applicationDao.getApplicationById(appId);

        return applicationMapper.toResponseDto(application);
    }

}
