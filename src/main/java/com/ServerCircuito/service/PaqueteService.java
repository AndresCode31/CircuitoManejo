package com.ServerCircuito.service;

import com.ServerCircuito.dto.PaqueteDto;
import com.ServerCircuito.model.Paquete;

import java.io.IOException;
import java.util.List;

public interface PaqueteService {
    Paquete createPaquete(PaqueteDto paqueteDto) throws IOException;
    Paquete getPaqueteById(Long id);
    List<Paquete> getAllPaquetes();
    Paquete updatePaquete(Long id, PaqueteDto paqueteDto) throws IOException;
    void deletePaquete(Long id);
}
