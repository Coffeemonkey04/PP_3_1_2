package com.coffeemonkey.security.demo.service;

import com.coffeemonkey.security.demo.dao.UserDao;
import com.coffeemonkey.security.demo.model.Role;
import com.coffeemonkey.security.demo.model.User;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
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
    public void addUser(String username, String password, List<Long> roleIds) {
        Set<Role> roles = roleIds.stream()
                .map(roleService::findById)
                .collect(Collectors.toSet());

        User user = new User(username, passwordEncoder.encode(password), roles);
        userDao.addUser(user);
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
    public User getUserByUsername(String username) {
        return userDao.getUserByUsername(username);
    }

    @Override
    public void updateUser(Long id, String username, String password, List<Long> roleIds) {
        Set<Role> roles = roleIds.stream()
                .map(roleService::findById)
                .collect(Collectors.toSet());
        User user = userDao.getUserById(id);

        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRoles(roles);
        userDao.updateUser(user);
    }
}
