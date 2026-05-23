package com.ServerCircuito.controller.alumno;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ServerCircuito.model.Paquete;
import com.ServerCircuito.service.PaqueteService;

@RestController
@RequestMapping("/api/alumno/paquetes")
public class AlumnoPaqueteController {
    @Autowired
    private PaqueteService paqueteService;

    @GetMapping
    public ResponseEntity<List<Paquete>> getAllPaquetes() {
        return ResponseEntity.ok(paqueteService.getAllPaquetes());
    }

}
