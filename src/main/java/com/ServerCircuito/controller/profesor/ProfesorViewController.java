package com.ServerCircuito.controller.profesor;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/profesor")
public class ProfesorViewController {

    @GetMapping
    public String dashboard() {
        return "profesor/dashboard";
    }
}
