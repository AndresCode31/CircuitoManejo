package com.ServerCircuito.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ServerCircuito.model.Paquete;
@Repository
public interface PaqueteRepository extends JpaRepository<Paquete,Long>{
    
}
