package com.coffeemonkey.security.demo.dao;

import com.coffeemonkey.security.demo.model.Role;

import java.util.List;

public interface RoleDao {
    Role findById(Long id);
    List<Role> findAll();
}
