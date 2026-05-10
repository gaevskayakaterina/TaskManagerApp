package com.example.taskmanager.controllers;


import com.example.taskmanager.models.Role;
import com.example.taskmanager.models.User;
import com.example.taskmanager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegistrationController {
    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/registration")
    public String addUser(User user, Model model){

        // Проверяем, существует ли пользователь с таким username
        if (userRepo.findByUsername(user.getUsername()) != null) {
            model.addAttribute("message", "User with this username already exists!");
            return "registration";
        }
        // Проверяем, существует ли пользователь с таким email
        if (userRepo.findByEmail(user.getEmail()) != null) {
            model.addAttribute("message", "User with this email already exists!");
            return "registration";
        }


        user.setPassword(passwordEncoder.encode(user.getPassword()));

        user.set_active(true);
        user.setRole(Role.ROLE_USER);

        userRepo.save(user);
        return "redirect:/login";
    }
    @GetMapping("/registration")
    public String registration(Model model) {
        model.addAttribute("user", new User());
        return "registration";
    }
}
