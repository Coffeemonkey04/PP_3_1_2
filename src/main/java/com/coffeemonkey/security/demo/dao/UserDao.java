package com.coffeemonkey.security.demo.dao;

import com.coffeemonkey.security.demo.model.User;

import java.util.List;

public interface UserDao {

    void addUser(User user);

    void removeUserById(long id);

    List<User> getAllUsers();

    User getUserById(long id);

    User getUserByUsername(String username);

    void updateUser(User user);
}
