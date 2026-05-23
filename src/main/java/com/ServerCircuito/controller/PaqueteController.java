package com.ServerCircuito.controller;

import com.ServerCircuito.model.Paquete;
import com.ServerCircuito.service.PaqueteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/paquetes")
public class PaqueteController {

    @Autowired
    private PaqueteService paqueteService;

    @GetMapping
    public String listarPaquetes(Model model) {
        List<Paquete> paquetes = paqueteService.getAllPaquetes();
        model.addAttribute("paquetes", paquetes);
        return "paquetes/lista";
    }

    @GetMapping("/{id}")
    public String verPaquete(@PathVariable Long id, Model model) {
        Paquete paquete = paqueteService.getPaqueteById(id);
        model.addAttribute("paquete", paquete);
        return "paquetes/detalle";
    }
}
