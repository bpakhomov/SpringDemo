package com.example.application_service.dao;

import com.example.application_service.entity.Role;
import com.example.application_service.enums.Roles;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
public class RoleDao extends BaseHibernateDao<Role, Integer> {

    private static final String FIND_BY_ROLE_QUERY = "from Role where role=:role";
    private static final String PARAMETER_ROLE = "role";

    public RoleDao(SessionFactory sessionFactory) {
        super(sessionFactory, Role.class);
    }

    public Role getUser() {
        return findByName(Roles.USER);
    }

    public Role getAdmin() {
        return findByName(Roles.ADMIN);
    }

    public Role findByName(Roles role) {
        return currentSession()
                .createQuery(FIND_BY_ROLE_QUERY, Role.class)
                .setParameter(PARAMETER_ROLE, role)
                .getSingleResultOrNull();
    }

    public void addRole(Role role) {
        save(role);
    }
}
