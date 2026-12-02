package com.example.scoring_service.dao;

import com.example.scoring_service.entity.Application;
import com.example.scoring_service.enums.ApplicationStatus;
import jakarta.persistence.LockModeType;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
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
    private static final int SECOND_APPLICATION_ID = 2;
    private static final int BATCH_SIZE = 100;
    private static final LocalDateTime CREATED_BEFORE = LocalDateTime.of(2026, 12, 2, 12, 0);
    private static final String SELECT_ALL_QUERY = "from Application";

    @Mock
    private SessionFactory sessionFactory;

    @Mock
    private Session session;

    @Mock
    private Query<Application> query;

    @Mock
    private Query<Integer> integerQuery;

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
    class FindByIdForUpdateTests {

        @Test
        void shouldReturnLockedApplicationWhenPresent() {
            Application application = new Application();
            when(session.find(Application.class, APPLICATION_ID, LockModeType.PESSIMISTIC_WRITE))
                    .thenReturn(application);

            Optional<Application> actualApplication = applicationDao.findByIdForUpdate(APPLICATION_ID);

            assertEquals(Optional.of(application), actualApplication);
        }

        @Test
        void shouldReturnEmptyWhenAbsent() {
            when(session.find(Application.class, APPLICATION_ID, LockModeType.PESSIMISTIC_WRITE))
                    .thenReturn(null);

            Optional<Application> actualApplication = applicationDao.findByIdForUpdate(APPLICATION_ID);

            assertTrue(actualApplication.isEmpty());
        }
    }

    @Nested
    class FindStuckApplicationIdsTests {

        @Test
        void shouldReturnStuckApplicationIdsWhenExist() {
            List<Integer> expectedIds = List.of(APPLICATION_ID, SECOND_APPLICATION_ID);
            stubStuckQuery(expectedIds);

            List<Integer> actualIds = applicationDao.findStuckApplicationIds(CREATED_BEFORE, BATCH_SIZE);

            assertEquals(expectedIds, actualIds);
        }

        @Test
        void shouldFilterByInProgressStatus() {
            stubStuckQuery(List.of());

            applicationDao.findStuckApplicationIds(CREATED_BEFORE, BATCH_SIZE);

            verify(integerQuery).setParameter("status", ApplicationStatus.IN_PROGRESS);
        }

        @Test
        void shouldFilterByCreatedBeforeTimestamp() {
            stubStuckQuery(List.of());

            applicationDao.findStuckApplicationIds(CREATED_BEFORE, BATCH_SIZE);

            verify(integerQuery).setParameter("createdBefore", CREATED_BEFORE);
        }

        @Test
        void shouldApplyBatchSizeLimit() {
            stubStuckQuery(List.of());

            applicationDao.findStuckApplicationIds(CREATED_BEFORE, BATCH_SIZE);

            verify(integerQuery).setMaxResults(BATCH_SIZE);
        }

        private void stubStuckQuery(List<Integer> ids) {
            when(session.createQuery(
                    "select a.id from Application a "
                            + "where a.status = :status "
                            + "and a.createdAt <= :createdBefore "
                            + "and not exists (select 1 from Decision d where d.application.id = a.id) "
                            + "order by a.id asc",
                    Integer.class
            )).thenReturn(integerQuery);
            when(integerQuery.setParameter("status", ApplicationStatus.IN_PROGRESS)).thenReturn(integerQuery);
            when(integerQuery.setParameter("createdBefore", CREATED_BEFORE)).thenReturn(integerQuery);
            when(integerQuery.setMaxResults(BATCH_SIZE)).thenReturn(integerQuery);
            when(integerQuery.getResultList()).thenReturn(ids);
        }
    }
}
