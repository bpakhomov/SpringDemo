package com.example.application_service.dao;

import com.example.application_service.entity.EmploymentPeriod;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
public class EmploymentPeriodDao extends BaseHibernateDao<EmploymentPeriod, Integer> {

    public EmploymentPeriodDao(SessionFactory sessionFactory) {
        super(sessionFactory, EmploymentPeriod.class);
    }
}
