package com.example.scoring_service.dao;

import com.example.scoring_service.entity.Application;
import com.example.scoring_service.enums.ApplicationStatus;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
public class ApplicationDao extends BaseHibernateDao<Application, Integer> {

    public ApplicationDao(SessionFactory sessionFactory) {
        super(sessionFactory, Application.class);
    }

    public void updateStatus(int applicationId, ApplicationStatus status) {
        currentSession()
                .createMutationQuery("update Application a set a.status = :status where a.id = :id")
                .setParameter("status", status)
                .setParameter("id", applicationId)
                .executeUpdate();
    }
}
