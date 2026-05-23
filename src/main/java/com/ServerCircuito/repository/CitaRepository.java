package com.ServerCircuito.repository;

import com.ServerCircuito.model.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {
    List<Cita> findByProfesorIdAndFechaHoraInicioBetween(Long profesorId, LocalDateTime startOfDay, LocalDateTime endOfDay);
    List<Cita> findByProfesorId(Long profesorId);
    List<Cita> findByAlumnoId(Long alumnoId);
    boolean existsByProfesorIdAndFechaHoraInicio(Long profesorId, LocalDateTime fechaHoraInicio);
}
