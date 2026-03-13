package com.coffeemonkey.security.demo.service;

import com.coffeemonkey.security.demo.model.Role;
import com.coffeemonkey.security.demo.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Service
@Transactional
public class RoleServiceImpl implements RoleService{

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Role findById(Long id) {
        return entityManager.find(Role.class, id);
    }

    @Override
    public List<Role> findAll() {
        return entityManager.createQuery("select u from Role u", Role.class).getResultList();
    }
}
