package com.coffeemonkey.security.demo;

import com.coffeemonkey.security.demo.model.Role;
import com.coffeemonkey.security.demo.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
public class DataInitializer {

    @PersistenceContext
    private EntityManager em;

    @Transactional
    public void init() {
        // Создаем роли
        Role adminRole = new Role();
        adminRole.setName("ROLE_ADMIN");
        em.persist(adminRole);

        Role userRole = new Role();
        userRole.setName("ROLE_USER");
        em.persist(userRole);

        // Создаем пользователей
        User admin = new User();
        admin.setAge(228);
        admin.setLastName("zalupov");
        admin.setFirstName("zalupa");
        admin.setEmail("zalupa@mail.ru");
        admin.setPassword(new BCryptPasswordEncoder().encode("zzz"));
        admin.setRoles(Set.of(adminRole, userRole));
        em.persist(admin);
    }
}
