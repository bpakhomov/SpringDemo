package com.example.scoring_service.dao;

import com.example.scoring_service.entity.Application;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
public class ApplicationDao extends BaseHibernateDao<Application, Integer> {

    public ApplicationDao(SessionFactory sessionFactory) {
        super(sessionFactory, Application.class);
    }
}
