package com.example.application_service.dao;

import com.example.application_service.dto.request.UserRequestDto;
import com.example.application_service.entity.User;
import com.example.application_service.service.RoleService;
import jakarta.persistence.criteria.Predicate;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.hibernate.query.criteria.HibernateCriteriaBuilder;
import org.hibernate.query.criteria.JpaCriteriaQuery;
import org.hibernate.query.criteria.JpaOrder;
import org.hibernate.query.criteria.JpaPath;
import org.hibernate.query.criteria.JpaPredicate;
import org.hibernate.query.criteria.JpaRoot;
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
    private static final int PAGE_LIMIT = 20;
    private static final int PAGE_OFFSET = 5;
    private static final String SELECT_ALL_QUERY = "from User";

    @Mock
    private SessionFactory sessionFactory;

    @Mock
    private RoleService roleService;

    @Mock
    private Session session;

    @Mock
    private Query<User> query;

    @Mock
    private HibernateCriteriaBuilder criteriaBuilder;

    @Mock
    private JpaCriteriaQuery<User> criteriaQuery;

    @Mock
    private JpaRoot<User> root;

    @Mock
    private JpaPath<Object> idPath;

    @Mock
    private JpaOrder idOrder;

    @Mock
    private JpaPredicate combinedPredicate;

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

    @Nested
    class GetUserByFiltersTests {

        @Test
        void shouldReturnPagedUsersOrderedById() {
            User user = new User();
            stubCriteriaQuery(List.of(user));

            List<User> actualUsers = userDao.getUserByFilters(new UserRequestDto(), PAGE_LIMIT, PAGE_OFFSET);

            assertEquals(List.of(user), actualUsers);
        }

        @Test
        void shouldOrderUsersByIdAscending() {
            stubCriteriaQuery(List.of());

            userDao.getUserByFilters(new UserRequestDto(), PAGE_LIMIT, PAGE_OFFSET);

            verify(criteriaQuery).orderBy(idOrder);
        }

        @Test
        void shouldApplyOffset() {
            stubCriteriaQuery(List.of());

            userDao.getUserByFilters(new UserRequestDto(), PAGE_LIMIT, PAGE_OFFSET);

            verify(query).setFirstResult(PAGE_OFFSET);
        }

        @Test
        void shouldApplyLimit() {
            stubCriteriaQuery(List.of());

            userDao.getUserByFilters(new UserRequestDto(), PAGE_LIMIT, PAGE_OFFSET);

            verify(query).setMaxResults(PAGE_LIMIT);
        }

        private void stubCriteriaQuery(List<User> users) {
            when(session.getCriteriaBuilder()).thenReturn(criteriaBuilder);
            when(criteriaBuilder.createQuery(User.class)).thenReturn(criteriaQuery);
            when(criteriaQuery.from(User.class)).thenReturn(root);
            when(criteriaBuilder.and(any(Predicate[].class))).thenReturn(combinedPredicate);
            when(root.get("id")).thenReturn(idPath);
            when(criteriaBuilder.asc(idPath)).thenReturn(idOrder);
            when(session.createQuery(criteriaQuery)).thenReturn(query);
            when(query.setFirstResult(PAGE_OFFSET)).thenReturn(query);
            when(query.setMaxResults(PAGE_LIMIT)).thenReturn(query);
            when(query.getResultList()).thenReturn(users);
        }
    }
}
