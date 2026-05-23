package com.ServerCircuito.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.ServerCircuito.dto.SignupRequest;
import com.ServerCircuito.service.auth.AuthService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/login")
    public String loginPage() {
        return "login"; // returns login.html
    }

    @GetMapping("/sign-up")
    public String signupPage(Model model) {
        model.addAttribute("signupRequest", new SignupRequest());
        return "sign-up"; // returns sign-up.html
    }

    @PostMapping("/sign-up")
    public String signupUser(@Valid @ModelAttribute SignupRequest signupRequest, BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", bindingResult.getFieldError().getDefaultMessage());
            return "sign-up";
        }

        if (authService.hasUserWithEmail(signupRequest.getEmail())) {
            model.addAttribute("error", "Ya existe un usuario con ese correo electrónico.");
            return "sign-up";
        }

        if ("DNI".equalsIgnoreCase(signupRequest.getDocumentType()) &&
                !signupRequest.getDocumentNumber().matches("^[0-9]{8}$")) {
            model.addAttribute("error", "DNI debe tener exactamente 8 dígitos.");
            return "sign-up";
        }

        authService.createUser(signupRequest);
        return "redirect:/login?registered=true";
    }

    @GetMapping("/")
    public String home() {
        return "index"; // Basic home page
    }

}
