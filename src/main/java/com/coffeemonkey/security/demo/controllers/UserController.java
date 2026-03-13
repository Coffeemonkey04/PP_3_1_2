package com.coffeemonkey.security.demo.controllers;

import com.coffeemonkey.security.demo.model.User;
import com.coffeemonkey.security.demo.service.RoleService;
import com.coffeemonkey.security.demo.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class UserController {

    private final UserService userService;
    private final RoleService roleService;

    public UserController(UserService service, RoleService roleService) {
        this.userService = service;
        this.roleService = roleService;
    }

    @GetMapping("/access-denied")
    public String accessDenied(ModelMap model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            User currentUser = (User) authentication.getPrincipal();
            model.addAttribute("currentUser", currentUser);
        }
        return "access-denied";
    }

    @GetMapping("/user")
    public String userPage(ModelMap model, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        model.addAttribute("user", currentUser);
        return "user";
    }

    @GetMapping(value = "/admin")
    public String getUsers(ModelMap model, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("users", userService.getAllUsers());
        return "admin";
    }

    @GetMapping(value = "/admin/add")
    public String showAddForm(ModelMap model) {
        model.addAttribute("newUser", new User());
        model.addAttribute("allRoles", roleService.findAll());
        return "add";
    }

    @PostMapping(value = "/admin/addUser")
    public String addUser(@RequestParam String username, @RequestParam String password, @RequestParam List<Long> roleIds) {
        userService.addUser(username, password, roleIds);
        return "redirect:/admin";
    }

    @GetMapping("/admin/editUser")
    public String showEditForm(@RequestParam("id") Long id, ModelMap model) {
        User user = userService.getUserById(id);
        model.addAttribute("user", user);
        model.addAttribute("allRoles", roleService.findAll());
        return "edit";
    }

    @PostMapping("/admin/updateUser")
    public String updateUser(@RequestParam Long id, @RequestParam String username, @RequestParam(required = false) String password, @RequestParam List<Long> roleIds) {
        userService.updateUser(id, username, password, roleIds);
        return "redirect:/admin";
    }

    @PostMapping("/admin/deleteUser")
    public String deleteUser(@RequestParam("id") Long id) {
        userService.removeUserById(id);
        return "redirect:/admin";
    }
}
