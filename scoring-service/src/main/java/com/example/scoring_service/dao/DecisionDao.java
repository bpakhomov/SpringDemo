package com.example.scoring_service.dao;

import com.example.scoring_service.entity.Decision;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
public class DecisionDao extends BaseHibernateDao<Decision, Integer> {

    public DecisionDao(SessionFactory sessionFactory) {
        super(sessionFactory, Decision.class);
    }
}
