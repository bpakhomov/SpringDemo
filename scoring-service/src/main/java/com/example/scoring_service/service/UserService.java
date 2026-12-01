package com.example.scoring_service.service;

import com.example.scoring_service.dao.UserDao;
import com.example.scoring_service.entity.User;
import com.example.scoring_service.exception.UserNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private static final String USER_NOT_FOUND_MESSAGE_PREFIX = "User not found: ";

    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    @Transactional(readOnly = true)
    public User getUserById(int userId) {
        return userDao.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(USER_NOT_FOUND_MESSAGE_PREFIX + userId));
    }
}
