package com.coffeemonkey.security.demo.controllers;

import com.coffeemonkey.security.demo.model.User;
import com.coffeemonkey.security.demo.service.RoleService;
import com.coffeemonkey.security.demo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final RoleService roleService;

    public AdminController(UserService service, RoleService roleService) {
        this.userService = service;
        this.roleService = roleService;
    }

    @GetMapping
    public String getUsers(ModelMap model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin";
    }

    @GetMapping(value = "/add")
    public String showAddForm(ModelMap model) {
        model.addAttribute("newUser", new User());
        model.addAttribute("allRoles", roleService.findAll());
        return "add";
    }

    @PostMapping(value = "/addUser")
    public String addUser(@RequestParam String firstName, @RequestParam String lastName, @RequestParam int age, @RequestParam String email, @RequestParam String password, @RequestParam List<Long> roleIds) {
        userService.addUser(firstName, lastName, age, email, password, roleIds);
        return "redirect:/admin";
    }

    @GetMapping("/editUser")
    public String showEditForm(@RequestParam("id") Long id, ModelMap model) {
        User user = userService.getUserById(id);
        model.addAttribute("user", user);
        model.addAttribute("allRoles", roleService.findAll());
        return "edit";
    }

    @PostMapping("/updateUser")
    public String updateUser(@RequestParam Long id, @RequestParam String firstName, @RequestParam String lastName, @RequestParam int age, @RequestParam String email, @RequestParam String password, @RequestParam List<Long> roleIds) {
        userService.updateUser(id, firstName, lastName, age, email, password, roleIds);
        return "redirect:/admin";
    }
    @GetMapping("/delete")
    public String showDeleteForm(@RequestParam("id") Long id, ModelMap model) {
        User user = userService.getUserById(id);
        model.addAttribute("user", user);
        return "delete";
    }

    @PostMapping("/deleteUser")
    public String deleteUser(@RequestParam("id") Long id) {
        userService.removeUserById(id);
        return "redirect:/admin";
    }
}
