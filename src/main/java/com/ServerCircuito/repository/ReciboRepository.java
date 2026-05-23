package com.ServerCircuito.repository;

import com.ServerCircuito.model.Recibo;
import com.ServerCircuito.model.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReciboRepository extends JpaRepository<Recibo, Long> {
    Optional<Recibo> findByCita(Cita cita);
}
