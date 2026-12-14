package com.spring.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    /**
     * DispatcherServlet is mapped to "/", so the context root needs a handler.
     * Without this mapping the application returns 404 at /GoogleClassroom/.
     */
    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }

    @GetMapping("/home")
    public String home() {
        return "home";
    }
}
