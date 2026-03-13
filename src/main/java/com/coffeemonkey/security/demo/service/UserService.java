package com.coffeemonkey.security.demo.service;

import com.coffeemonkey.security.demo.model.Role;
import com.coffeemonkey.security.demo.model.User;

import java.util.List;
import java.util.Set;

public interface UserService {

    void addUser(String username, String password, List<Long> roleIds);

    void removeUserById(long id);

    List<User> getAllUsers();

    User getUserById(long id);

    User getUserByUsername(String username);

    void updateUser(Long id, String username, String password, List<Long> roleIds);
}
