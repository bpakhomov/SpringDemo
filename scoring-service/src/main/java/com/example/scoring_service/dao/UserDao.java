package com.example.scoring_service.dao;

import com.example.scoring_service.entity.User;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
public class UserDao extends BaseHibernateDao<User, Integer> {

    public UserDao(SessionFactory sessionFactory) {
        super(sessionFactory, User.class);
    }
}
