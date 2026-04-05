package com.coffeemonkey.security.demo.controllers;

import com.coffeemonkey.security.demo.model.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class CurrentUserModelAttributeControllerAdvice {

    @ModelAttribute("currentUser")
    public User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            try {
                return (User) auth.getPrincipal();
            }
            catch (ClassCastException e) {
                return null;
            }
        }
        return null;
    }

    @ModelAttribute("activeSidebar")
    public String determineActiveSidebar(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri != null) {
            if (uri.contains("/admin")) return "admin";
            if (uri.contains("/user")) return "user";
        }
        return ""; // По умолчанию ничего не активно
    }
}
