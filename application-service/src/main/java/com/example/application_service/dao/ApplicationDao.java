package com.example.application_service.dao;

import com.example.application_service.entity.Application;
import com.example.application_service.enums.ApplicationStatus;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ApplicationDao extends BaseHibernateDao<Application, Integer> {

    @Autowired
    public ApplicationDao(SessionFactory sessionFactory) {
        super(sessionFactory, Application.class);
    }

    public void addApplication(Application application) {
        save(application);
    }

    public Application getApplicationById(int applicationId) {
        return findById(applicationId).orElse(null);
    }

    public List<Application> getApplicationsByUser(int userId) {
        return currentSession()
                .createQuery("from Application where user.id = :userId order by id asc", Application.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    public List<Application> getAllAccepted() {
        return currentSession()
                .createQuery("from Application where status = :status order by id asc", Application.class)
                .setParameter("status", ApplicationStatus.ACCEPTED)
                .getResultList();
    }

    public List<Application> getAllApplications(int limit, int offset) {
        return currentSession()
                .createQuery("from Application order by id asc", Application.class)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }
}
