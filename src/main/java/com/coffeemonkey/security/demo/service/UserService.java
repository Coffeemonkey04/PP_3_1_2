package com.coffeemonkey.security.demo.service;

import com.coffeemonkey.security.demo.model.User;

import java.util.List;

public interface UserService {

    void addUser(String firstName, String lastName, int age, String email, String password, List<Long> roleIds);

    void removeUserById(long id);

    List<User> getAllUsers();

    User getUserById(long id);

    User getUserByEmail(String email);

    void updateUser(Long id, String firstName, String lastName, int age, String email, String password, List<Long> roleIds);
}
