package com.example.application_service.dao;

import com.example.application_service.entity.Application;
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
class ApplicationDaoTest {

    private static final int APPLICATION_ID = 1;
    private static final int PAGE_LIMIT = 20;
    private static final int PAGE_OFFSET = 5;
    private static final String SELECT_ALL_QUERY = "from Application";

    @Mock
    private SessionFactory sessionFactory;

    @Mock
    private Session session;

    @Mock
    private Query<Application> query;

    private ApplicationDao applicationDao;

    @BeforeEach
    void setUp() {
        when(sessionFactory.getCurrentSession()).thenReturn(session);
        applicationDao = new ApplicationDao(sessionFactory);
    }

    @Test
    void saveShouldPersistApplication() {
        Application application = new Application();

        applicationDao.save(application);

        verify(session).persist(application);
    }

    @Test
    void updateShouldMergeApplication() {
        Application application = new Application();

        applicationDao.update(application);

        verify(session).merge(application);
    }

    @Nested
    class FindByIdTests {

        @Test
        void shouldReturnApplicationWhenPresent() {
            Application application = new Application();
            when(session.find(Application.class, APPLICATION_ID)).thenReturn(application);

            Optional<Application> actualApplication = applicationDao.findById(APPLICATION_ID);

            assertEquals(Optional.of(application), actualApplication);
        }

        @Test
        void shouldReturnEmptyWhenAbsent() {
            when(session.find(Application.class, APPLICATION_ID)).thenReturn(null);

            Optional<Application> actualApplication = applicationDao.findById(APPLICATION_ID);

            assertTrue(actualApplication.isEmpty());
        }
    }

    @Nested
    class FindAllTests {

        @Test
        void shouldReturnApplicationsWhenExist() {
            Application application = new Application();
            when(session.createQuery(SELECT_ALL_QUERY, Application.class)).thenReturn(query);
            when(query.getResultList()).thenReturn(List.of(application));

            List<Application> actualApplications = applicationDao.findAll();

            assertEquals(List.of(application), actualApplications);
        }

        @Test
        void shouldReturnEmptyListWhenNoneExist() {
            when(session.createQuery(SELECT_ALL_QUERY, Application.class)).thenReturn(query);
            when(query.getResultList()).thenReturn(List.of());

            List<Application> actualApplications = applicationDao.findAll();

            assertTrue(actualApplications.isEmpty());
        }
    }

    @Nested
    class DeleteByIdTests {

        @Test
        void shouldRemoveApplicationWhenPresent() {
            Application application = new Application();
            when(session.find(Application.class, APPLICATION_ID)).thenReturn(application);

            applicationDao.deleteById(APPLICATION_ID);

            verify(session).remove(application);
        }

        @Test
        void shouldNotRemoveWhenAbsent() {
            when(session.find(Application.class, APPLICATION_ID)).thenReturn(null);

            applicationDao.deleteById(APPLICATION_ID);

            verify(session, never()).remove(any());
        }
    }

    @Nested
    class GetAllApplicationsTests {

        @Test
        void shouldReturnApplicationsOrderedByIdWithPagination() {
            Application application = new Application();
            when(session.createQuery("from Application order by id asc", Application.class)).thenReturn(query);
            when(query.setFirstResult(PAGE_OFFSET)).thenReturn(query);
            when(query.setMaxResults(PAGE_LIMIT)).thenReturn(query);
            when(query.getResultList()).thenReturn(List.of(application));

            List<Application> actualApplications = applicationDao.getAllApplications(PAGE_LIMIT, PAGE_OFFSET);

            assertEquals(List.of(application), actualApplications);
        }
    }
}
