package com.coffeemonkey.security.demo.service;

import com.coffeemonkey.security.demo.model.Role;

import java.util.List;

public interface RoleService {

    Role findById(Long id);
    List<Role> findAll();
}
