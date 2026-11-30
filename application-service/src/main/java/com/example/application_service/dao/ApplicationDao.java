package com.example.application_service.dao;

import com.example.application_service.entity.Application;
import com.example.application_service.enums.ApplicationStatus;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ApplicationDao extends BaseHibernateDao<Application, Integer> {

    private static final String FIND_BY_USER_QUERY = "from Application where user.id=:userId";
    private static final String FIND_BY_STATUS_QUERY = "from Application where status=:status";
    private static final String FIND_ALL_QUERY = "from Application";
    private static final String PARAMETER_USER_ID = "userId";
    private static final String PARAMETER_STATUS = "status";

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
                .createQuery(FIND_BY_USER_QUERY, Application.class)
                .setParameter(PARAMETER_USER_ID, userId)
                .getResultList();
    }

    public List<Application> getAllAccepted() {
        return currentSession()
                .createQuery(FIND_BY_STATUS_QUERY, Application.class)
                .setParameter(PARAMETER_STATUS, ApplicationStatus.ACCEPTED)
                .getResultList();
    }

    public List<Application> getAllApplications(int limit, int offset) {
        return currentSession()
                .createQuery(FIND_ALL_QUERY, Application.class)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }
}
