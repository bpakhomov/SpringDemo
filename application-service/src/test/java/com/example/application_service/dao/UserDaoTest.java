package com.example.application_service.dao;

import com.example.application_service.entity.User;
import com.example.application_service.service.RoleService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDaoTest {

    private static final int USER_ID = 1;
    private static final String SELECT_ALL_QUERY = "from User";

    @Mock
    private SessionFactory sessionFactory;

    @Mock
    private RoleService roleService;

    @Mock
    private Session session;

    @Mock
    private Query<User> query;

    private UserDao userDao;

    @BeforeEach
    void setUp() {
        when(sessionFactory.getCurrentSession()).thenReturn(session);
        userDao = new UserDao(sessionFactory, roleService);
    }

    @Test
    void saveShouldPersistUser() {
        User user = new User();

        userDao.save(user);

        verify(session).persist(user);
    }

    @Test
    void updateShouldMergeUser() {
        User user = new User();

        userDao.update(user);

        verify(session).merge(user);
    }

    @Nested
    class FindByIdTests {

        @Test
        void shouldReturnUserWhenPresent() {
            User user = new User();
            when(session.find(User.class, USER_ID)).thenReturn(user);

            Optional<User> actualUser = userDao.findById(USER_ID);

            assertEquals(Optional.of(user), actualUser);
        }

        @Test
        void shouldReturnEmptyWhenAbsent() {
            when(session.find(User.class, USER_ID)).thenReturn(null);

            Optional<User> actualUser = userDao.findById(USER_ID);

            assertTrue(actualUser.isEmpty());
        }
    }

    @Nested
    class FindAllTests {

        @Test
        void shouldReturnUsersWhenExist() {
            User user = new User();
            when(session.createQuery(SELECT_ALL_QUERY, User.class)).thenReturn(query);
            when(query.getResultList()).thenReturn(List.of(user));

            List<User> actualUsers = userDao.findAll();

            assertEquals(List.of(user), actualUsers);
        }

        @Test
        void shouldReturnEmptyListWhenNoneExist() {
            when(session.createQuery(SELECT_ALL_QUERY, User.class)).thenReturn(query);
            when(query.getResultList()).thenReturn(List.of());

            List<User> actualUsers = userDao.findAll();

            assertTrue(actualUsers.isEmpty());
        }
    }

    @Nested
    class DeleteByIdTests {

        @Test
        void shouldRemoveUserWhenPresent() {
            User user = new User();
            when(session.find(User.class, USER_ID)).thenReturn(user);

            userDao.deleteById(USER_ID);

            verify(session).remove(user);
        }

        @Test
        void shouldNotRemoveWhenAbsent() {
            when(session.find(User.class, USER_ID)).thenReturn(null);

            userDao.deleteById(USER_ID);

            verify(session, never()).remove(any());
        }
    }
}
