package com.ServerCircuito.service;

import com.ServerCircuito.dto.PaqueteDto;
import com.ServerCircuito.model.Paquete;
import com.ServerCircuito.repository.PaqueteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
public class PaqueteServiceImpl implements PaqueteService {

    @Autowired
    private PaqueteRepository paqueteRepository;

    @Override
    public Paquete createPaquete(PaqueteDto paqueteDto) throws IOException {
        Paquete paquete = new Paquete();
        paquete.setTipo(paqueteDto.getTipo());
        paquete.setPrecio(paqueteDto.getPrecio());
        paquete.setHoras(paqueteDto.getHoras()); // Set horas
        paquete.setDescripcion(paqueteDto.getDescripcion());
        if (paqueteDto.getImg() != null && !paqueteDto.getImg().isEmpty()) {
            paquete.setImg(Base64.getDecoder().decode(paqueteDto.getImg()));
        }
        return paqueteRepository.save(paquete);
    }

    @Override
    public Paquete getPaqueteById(Long id) {
        Optional<Paquete> optionalPaquete = paqueteRepository.findById(id);
        return optionalPaquete.orElse(null);
    }

    @Override
    public List<Paquete> getAllPaquetes() {
        return paqueteRepository.findAll();
    }

    @Override
    public Paquete updatePaquete(Long id, PaqueteDto paqueteDto) throws IOException {
        Optional<Paquete> optionalPaquete = paqueteRepository.findById(id);
        if (optionalPaquete.isPresent()) {
            Paquete existingPaquete = optionalPaquete.get();
            existingPaquete.setTipo(paqueteDto.getTipo());
            existingPaquete.setPrecio(paqueteDto.getPrecio());
            existingPaquete.setHoras(paqueteDto.getHoras()); // Update horas
            existingPaquete.setDescripcion(paqueteDto.getDescripcion());
            if (paqueteDto.getImg() != null && !paqueteDto.getImg().isEmpty()) {
                existingPaquete.setImg(Base64.getDecoder().decode(paqueteDto.getImg()));
            }
            return paqueteRepository.save(existingPaquete);
        }
        return null;
    }

    @Override
    public void deletePaquete(Long id) {
        paqueteRepository.deleteById(id);
    }
}
