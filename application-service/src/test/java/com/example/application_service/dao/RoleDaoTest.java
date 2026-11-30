package com.example.application_service.dao;

import com.example.application_service.entity.Role;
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
class RoleDaoTest {

    private static final int ROLE_ID = 1;
    private static final String SELECT_ALL_QUERY = "from Role";

    @Mock
    private SessionFactory sessionFactory;

    @Mock
    private Session session;

    @Mock
    private Query<Role> query;

    private RoleDao roleDao;

    @BeforeEach
    void setUp() {
        when(sessionFactory.getCurrentSession()).thenReturn(session);
        roleDao = new RoleDao(sessionFactory);
    }

    @Test
    void saveShouldPersistRole() {
        Role role = new Role();

        roleDao.save(role);

        verify(session).persist(role);
    }

    @Test
    void updateShouldMergeRole() {
        Role role = new Role();

        roleDao.update(role);

        verify(session).merge(role);
    }

    @Nested
    class FindByIdTests {

        @Test
        void shouldReturnRoleWhenPresent() {
            Role role = new Role();
            when(session.find(Role.class, ROLE_ID)).thenReturn(role);

            Optional<Role> actualRole = roleDao.findById(ROLE_ID);

            assertEquals(Optional.of(role), actualRole);
        }

        @Test
        void shouldReturnEmptyWhenAbsent() {
            when(session.find(Role.class, ROLE_ID)).thenReturn(null);

            Optional<Role> actualRole = roleDao.findById(ROLE_ID);

            assertTrue(actualRole.isEmpty());
        }
    }

    @Nested
    class FindAllTests {

        @Test
        void shouldReturnRolesWhenExist() {
            Role role = new Role();
            when(session.createQuery(SELECT_ALL_QUERY, Role.class)).thenReturn(query);
            when(query.getResultList()).thenReturn(List.of(role));

            List<Role> actualRoles = roleDao.findAll();

            assertEquals(List.of(role), actualRoles);
        }

        @Test
        void shouldReturnEmptyListWhenNoneExist() {
            when(session.createQuery(SELECT_ALL_QUERY, Role.class)).thenReturn(query);
            when(query.getResultList()).thenReturn(List.of());

            List<Role> actualRoles = roleDao.findAll();

            assertTrue(actualRoles.isEmpty());
        }
    }

    @Nested
    class DeleteByIdTests {

        @Test
        void shouldRemoveRoleWhenPresent() {
            Role role = new Role();
            when(session.find(Role.class, ROLE_ID)).thenReturn(role);

            roleDao.deleteById(ROLE_ID);

            verify(session).remove(role);
        }

        @Test
        void shouldNotRemoveWhenAbsent() {
            when(session.find(Role.class, ROLE_ID)).thenReturn(null);

            roleDao.deleteById(ROLE_ID);

            verify(session, never()).remove(any());
        }
    }
}
