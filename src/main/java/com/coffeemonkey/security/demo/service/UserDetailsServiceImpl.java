package com.coffeemonkey.security.demo.service;

import com.coffeemonkey.security.demo.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        try {
            // 1. Ищем пользователя по username
            User user = entityManager.createQuery(
                            "SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.username = :username",
                            User.class)
                    .setParameter("username", username)
                    .getSingleResult();

            System.out.println("✅ Найден пользователь: " + user.getUsername());
            System.out.println("   Роли: " + user.getRoles());

            return user;

        } catch (NoResultException e) {
            throw new UsernameNotFoundException("Пользователь не найден: " + username);
        }
    }
}
