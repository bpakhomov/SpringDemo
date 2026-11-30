package com.example.application_service.dao;

import com.example.application_service.entity.EmploymentPeriod;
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
class EmploymentPeriodDaoTest {

    private static final int EMPLOYMENT_PERIOD_ID = 1;
    private static final String SELECT_ALL_QUERY = "from EmploymentPeriod";

    @Mock
    private SessionFactory sessionFactory;

    @Mock
    private Session session;

    @Mock
    private Query<EmploymentPeriod> query;

    private EmploymentPeriodDao employmentPeriodDao;

    @BeforeEach
    void setUp() {
        when(sessionFactory.getCurrentSession()).thenReturn(session);
        employmentPeriodDao = new EmploymentPeriodDao(sessionFactory);
    }

    @Test
    void saveShouldPersistEmploymentPeriod() {
        EmploymentPeriod employmentPeriod = new EmploymentPeriod();

        employmentPeriodDao.save(employmentPeriod);

        verify(session).persist(employmentPeriod);
    }

    @Test
    void updateShouldMergeEmploymentPeriod() {
        EmploymentPeriod employmentPeriod = new EmploymentPeriod();

        employmentPeriodDao.update(employmentPeriod);

        verify(session).merge(employmentPeriod);
    }

    @Nested
    class FindByIdTests {

        @Test
        void shouldReturnEmploymentPeriodWhenPresent() {
            EmploymentPeriod employmentPeriod = new EmploymentPeriod();
            when(session.find(EmploymentPeriod.class, EMPLOYMENT_PERIOD_ID)).thenReturn(employmentPeriod);

            Optional<EmploymentPeriod> actualPeriod = employmentPeriodDao.findById(EMPLOYMENT_PERIOD_ID);

            assertEquals(Optional.of(employmentPeriod), actualPeriod);
        }

        @Test
        void shouldReturnEmptyWhenAbsent() {
            when(session.find(EmploymentPeriod.class, EMPLOYMENT_PERIOD_ID)).thenReturn(null);

            Optional<EmploymentPeriod> actualPeriod = employmentPeriodDao.findById(EMPLOYMENT_PERIOD_ID);

            assertTrue(actualPeriod.isEmpty());
        }
    }

    @Nested
    class FindAllTests {

        @Test
        void shouldReturnEmploymentPeriodsWhenExist() {
            EmploymentPeriod employmentPeriod = new EmploymentPeriod();
            when(session.createQuery(SELECT_ALL_QUERY, EmploymentPeriod.class)).thenReturn(query);
            when(query.getResultList()).thenReturn(List.of(employmentPeriod));

            List<EmploymentPeriod> actualPeriods = employmentPeriodDao.findAll();

            assertEquals(List.of(employmentPeriod), actualPeriods);
        }

        @Test
        void shouldReturnEmptyListWhenNoneExist() {
            when(session.createQuery(SELECT_ALL_QUERY, EmploymentPeriod.class)).thenReturn(query);
            when(query.getResultList()).thenReturn(List.of());

            List<EmploymentPeriod> actualPeriods = employmentPeriodDao.findAll();

            assertTrue(actualPeriods.isEmpty());
        }
    }

    @Nested
    class DeleteByIdTests {

        @Test
        void shouldRemoveEmploymentPeriodWhenPresent() {
            EmploymentPeriod employmentPeriod = new EmploymentPeriod();
            when(session.find(EmploymentPeriod.class, EMPLOYMENT_PERIOD_ID)).thenReturn(employmentPeriod);

            employmentPeriodDao.deleteById(EMPLOYMENT_PERIOD_ID);

            verify(session).remove(employmentPeriod);
        }

        @Test
        void shouldNotRemoveWhenAbsent() {
            when(session.find(EmploymentPeriod.class, EMPLOYMENT_PERIOD_ID)).thenReturn(null);

            employmentPeriodDao.deleteById(EMPLOYMENT_PERIOD_ID);

            verify(session, never()).remove(any());
        }
    }
}
