package com.ServerCircuito.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ServerCircuito.model.Paquete;
import com.ServerCircuito.service.PaqueteService;

@Controller
@RequestMapping("/principal")
public class PrincipalController {

    @Autowired
    private PaqueteService paqueteService;

    @GetMapping
    public String getAllPaquetes(Model model) {
        List<Paquete> paquetes = paqueteService.getAllPaquetes();
        model.addAttribute("paquetes", paquetes);
        return "paquetes/list"; // We will create this template
    }

    @GetMapping("/{id}")
    public String getPaqueteById(@PathVariable Long id, Model model) {
        Paquete paquete = paqueteService.getPaqueteById(id);
        model.addAttribute("paquete", paquete);
        return "paquetes/detail"; // We will create this template
    }
}
