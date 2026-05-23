package com.ServerCircuito.controller.admin;

import com.ServerCircuito.dto.PaqueteDto;
import com.ServerCircuito.model.Paquete;
import com.ServerCircuito.service.PaqueteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/admin/paquetes")
public class AdminPaqueteController {

    @Autowired
    private PaqueteService paqueteService;

    @PostMapping
    public ResponseEntity<Paquete> createPaquete(@RequestBody PaqueteDto paqueteDto) {
        try {
            Paquete createdPaquete = paqueteService.createPaquete(paqueteDto);
            return new ResponseEntity<>(createdPaquete, HttpStatus.CREATED);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public ResponseEntity<List<Paquete>> getAllPaquetes() {
        List<Paquete> paquetes = paqueteService.getAllPaquetes();
        return new ResponseEntity<>(paquetes, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Paquete> updatePaquete(@PathVariable Long id, @RequestBody PaqueteDto paqueteDto) {
        try {
            Paquete updatedPaquete = paqueteService.updatePaquete(id, paqueteDto);
            if (updatedPaquete != null) {
                return new ResponseEntity<>(updatedPaquete, HttpStatus.OK);
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaquete(@PathVariable Long id) {
        paqueteService.deletePaquete(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
