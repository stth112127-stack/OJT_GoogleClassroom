package com.spring.controller;

import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.dto.UserDTO;
import com.spring.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/register")
    public String showRegisterPage(Model model) {

        model.addAttribute("user", new UserDTO());

        return "register";
    }

   

    @PostMapping("/register")
    public String processRegister(
            @Valid @ModelAttribute("user") UserDTO user,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {

            model.addAttribute(
                "error", firstError(bindingResult)
            );

            return "register";
        }

        try {

            if (!userService.registerUser(user)) {

                model.addAttribute(
                    "error", "Email already exists!"
                );

                return "register";
            }

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

            return "register";
        }

        return "redirect:/login?registered=success";
    }

    @GetMapping("/login")
    public String showLoginPage() {

        return "login";
    }


    @PostMapping("/login")
    public String processLogin(
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            HttpSession session,
            Model model) {

        UserDTO user =
                userService.loginUser(email, password);

        if (user == null) {

            model.addAttribute(
                "error", "Invalid Email or Password!"
            );

            return "login";
        }

        session.setAttribute("loggedInUser", user);

        return "redirect:/classroom/dashboard";
    }

  

    @GetMapping("/logout")
    public String logout(
            HttpSession session,
            HttpServletResponse response) {

        session.invalidate();

        response.setHeader(
            "Cache-Control",
            "no-cache, no-store, must-revalidate"
        );

        response.setHeader("Pragma", "no-cache");

        response.setDateHeader("Expires", 0);

        return "redirect:/login";
    }

  
    private String firstError(
            BindingResult bindingResult) {

        if (bindingResult.getAllErrors().isEmpty()) {

            return "Please check your input.";
        }

        String message = bindingResult
                .getAllErrors()
                .get(0)
                .getDefaultMessage();

        return (message == null || message.trim().isEmpty())
                ? "Please check your input."
                : message;
    }
}