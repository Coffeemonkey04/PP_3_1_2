package com.coffeemonkey.security.demo.service;

import com.coffeemonkey.security.demo.dao.UserDao;
import com.coffeemonkey.security.demo.model.Role;
import com.coffeemonkey.security.demo.model.User;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService{

    private final UserDao userDao;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserDao userDao, PasswordEncoder passwordEncoder, RoleService roleService) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
        this.roleService = roleService;
    }

    @Override
    public User addUser(String firstName, String lastName, int age, String email, String password, List<Long> roleIds) {
        if (roleIds == null) roleIds = new ArrayList<>();
        Set<Role> roles = roleIds.stream()
                .map(roleService::findById)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        User user = new User(firstName, lastName, age, email, passwordEncoder.encode(password), roles);
        return userDao.addUser(user);
    }

    @Override
    public void removeUserById(long id) {
        userDao.removeUserById(id);
    }

    @Override
    public List<User> getAllUsers() {
        return userDao.getAllUsers();
    }

    @Override
    public User getUserById(long id) {
        return userDao.getUserById(id);
    }

    @Override
    public User getUserByEmail(String email) {
        return userDao.getUserByEmail(email);
    }

    @Override
    public User updateUser(Long id, String firstName, String lastName, int age, String email, String password, List<Long> roleIds) {
        Set<Role> roles = roleIds.stream()
                .map(roleService::findById)
                .collect(Collectors.toSet());
        User user = userDao.getUserById(id);

        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setAge(age);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRoles(roles);
        return userDao.updateUser(user);
    }
}
