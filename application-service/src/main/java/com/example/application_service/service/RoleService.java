package com.example.application_service.service;

import com.example.application_service.dao.RoleDao;
import com.example.application_service.entity.Role;
import com.example.application_service.enums.Roles;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RoleService {

    private final RoleDao roleDao;

    public RoleService(RoleDao roleDao) {
        this.roleDao = roleDao;
    }

    public Role getAdmin() {
        return roleDao.getAdmin();
    }

    public Role getUser() {
        return roleDao.getUser();
    }

    public Role findByName(Roles role) {
        return roleDao.findByName(role);
    }

    public void addRole(Role role) {
        roleDao.addRole(role);
    }

}
