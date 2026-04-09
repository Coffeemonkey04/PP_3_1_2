package com.coffeemonkey.security.demo.controllers;

import com.coffeemonkey.security.demo.model.User;
import com.coffeemonkey.security.demo.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserRestController {

    private final UserService userService;

    public UserRestController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<User> getCurrentUser(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return ResponseEntity.ok(user);
    }

    @PutMapping("/me")
    public ResponseEntity<User> updateMyProfile(Authentication authentication, @RequestBody User user) {
        User currentUser = (User) authentication.getPrincipal();
        User updated = userService.updateUser(currentUser.getId(), user.getFirstName(), user.getLastName(),
                user.getAge(), user.getEmail(),
                user.getPassword(), user.getRoleIds());
        return ResponseEntity.ok(updated);
    }
}