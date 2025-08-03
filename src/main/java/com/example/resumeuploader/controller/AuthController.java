package com.example.resumeuploader.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.resumeuploader.model.User;
import com.example.resumeuploader.service.SupabaseAuthService;

/**
 * Controller to handle user authentication (registration and login).
 */
@Controller
@RequestMapping("/auth")
public class AuthController {

    private final SupabaseAuthService authService;

    public AuthController(SupabaseAuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user, Model model) {
        boolean success = authService.signUp(user);
        if (success) {
            return "redirect:/auth/login?registration_success";
        } else {
            model.addAttribute("error", "Registration failed. Please try again.");
            return "register";
        }
    }

    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("user", new User());
        return "login";
    }

    @PostMapping("/login")
    public String loginUser(@ModelAttribute User user, Model model) {
        boolean success = authService.signIn(user);
        if (success) {
            // In a real app, you would manage a session token here.
            // For this simple example, we'll just redirect to the upload page.
            return "redirect:/resume/upload";
        } else {
            model.addAttribute("error", "Invalid email or password.");
            return "login";
        }
    }
}
