package com.coffeemonkey.security.demo.dao;

import com.coffeemonkey.security.demo.model.User;

import java.util.List;

public interface UserDao {

    User addUser(User user);

    void removeUserById(long id);

    List<User> getAllUsers();

    User getUserById(long id);

    User getUserByEmail(String email);

    User updateUser(User user);
}
