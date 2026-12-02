package com.example.scoring_service.dao;

import com.example.scoring_service.entity.Decision;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DecisionDaoTest {

    private static final int DECISION_ID = 1;
    private static final int APPLICATION_ID = 10;
    private static final int EXISTING_MARKER = 1;
    private static final String SELECT_ALL_QUERY = "from Decision";
    private static final String EXISTS_BY_APPLICATION_ID_QUERY =
            "select 1 from Decision d where d.application.id = :applicationId";

    @Mock
    private SessionFactory sessionFactory;

    @Mock
    private Session session;

    @Mock
    private Query<Decision> query;

    @Mock
    private Query<Integer> integerQuery;

    private DecisionDao decisionDao;

    @BeforeEach
    void setUp() {
        when(sessionFactory.getCurrentSession()).thenReturn(session);
        decisionDao = new DecisionDao(sessionFactory);
    }

    @Test
    void saveShouldPersistDecision() {
        Decision decision = new Decision();

        decisionDao.save(decision);

        verify(session).persist(decision);
    }

    @Test
    void updateShouldMergeDecision() {
        Decision decision = new Decision();

        decisionDao.update(decision);

        verify(session).merge(decision);
    }

    @Nested
    class FindByIdTests {

        @Test
        void shouldReturnDecisionWhenPresent() {
            Decision decision = new Decision();
            when(session.find(Decision.class, DECISION_ID)).thenReturn(decision);

            Optional<Decision> actualDecision = decisionDao.findById(DECISION_ID);

            assertEquals(Optional.of(decision), actualDecision);
        }

        @Test
        void shouldReturnEmptyWhenAbsent() {
            when(session.find(Decision.class, DECISION_ID)).thenReturn(null);

            Optional<Decision> actualDecision = decisionDao.findById(DECISION_ID);

            assertTrue(actualDecision.isEmpty());
        }
    }

    @Nested
    class FindAllTests {

        @Test
        void shouldReturnDecisionsWhenExist() {
            Decision decision = new Decision();
            when(session.createQuery(SELECT_ALL_QUERY, Decision.class)).thenReturn(query);
            when(query.getResultList()).thenReturn(List.of(decision));

            List<Decision> actualDecisions = decisionDao.findAll();

            assertEquals(List.of(decision), actualDecisions);
        }

        @Test
        void shouldReturnEmptyListWhenNoneExist() {
            when(session.createQuery(SELECT_ALL_QUERY, Decision.class)).thenReturn(query);
            when(query.getResultList()).thenReturn(List.of());

            List<Decision> actualDecisions = decisionDao.findAll();

            assertTrue(actualDecisions.isEmpty());
        }
    }

    @Nested
    class DeleteByIdTests {

        @Test
        void shouldRemoveDecisionWhenPresent() {
            Decision decision = new Decision();
            when(session.find(Decision.class, DECISION_ID)).thenReturn(decision);

            decisionDao.deleteById(DECISION_ID);

            verify(session).remove(decision);
        }

        @Test
        void shouldNotRemoveWhenAbsent() {
            when(session.find(Decision.class, DECISION_ID)).thenReturn(null);

            decisionDao.deleteById(DECISION_ID);

            verify(session, never()).remove(any());
        }
    }

    @Nested
    class ExistsByApplicationIdTests {

        @Test
        void shouldReturnTrueWhenDecisionExists() {
            when(session.createQuery(EXISTS_BY_APPLICATION_ID_QUERY, Integer.class)).thenReturn(integerQuery);
            when(integerQuery.setParameter("applicationId", APPLICATION_ID)).thenReturn(integerQuery);
            when(integerQuery.setMaxResults(1)).thenReturn(integerQuery);
            when(integerQuery.uniqueResult()).thenReturn(EXISTING_MARKER);

            boolean actualResult = decisionDao.existsByApplicationId(APPLICATION_ID);

            assertTrue(actualResult);
        }

        @Test
        void shouldReturnFalseWhenDecisionDoesNotExist() {
            when(session.createQuery(EXISTS_BY_APPLICATION_ID_QUERY, Integer.class)).thenReturn(integerQuery);
            when(integerQuery.setParameter("applicationId", APPLICATION_ID)).thenReturn(integerQuery);
            when(integerQuery.setMaxResults(1)).thenReturn(integerQuery);
            when(integerQuery.uniqueResult()).thenReturn(null);

            boolean actualResult = decisionDao.existsByApplicationId(APPLICATION_ID);

            assertFalse(actualResult);
        }
    }
}
