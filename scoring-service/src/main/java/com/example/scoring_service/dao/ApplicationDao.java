package com.example.scoring_service.dao;

import com.example.scoring_service.entity.Application;
import com.example.scoring_service.enums.ApplicationStatus;
import jakarta.persistence.LockModeType;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ApplicationDao extends BaseHibernateDao<Application, Integer> {

    public ApplicationDao(SessionFactory sessionFactory) {
        super(sessionFactory, Application.class);
    }

    public Optional<Application> findByIdForUpdate(int applicationId) {
        return Optional.ofNullable(
                currentSession().find(Application.class, applicationId, LockModeType.PESSIMISTIC_WRITE)
        );
    }

    public List<Integer> findStuckApplicationIds(LocalDateTime createdBefore, int batchSize) {
        return currentSession()
                .createQuery(
                        "select a.id from Application a "
                                + "where a.status = :status "
                                + "and a.createdAt <= :createdBefore "
                                + "and not exists (select 1 from Decision d where d.application.id = a.id) "
                                + "order by a.id asc",
                        Integer.class
                )
                .setParameter("status", ApplicationStatus.IN_PROGRESS)
                .setParameter("createdBefore", createdBefore)
                .setMaxResults(batchSize)
                .getResultList();
    }
}
