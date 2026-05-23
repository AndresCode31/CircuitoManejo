package com.ServerCircuito.service;

import com.ServerCircuito.dto.CitaDto;
import com.ServerCircuito.enums.EstadoCita;
import com.ServerCircuito.model.Cita;
import com.ServerCircuito.model.Recibo; // Import Receipt model
import com.ServerCircuito.model.User;
import com.ServerCircuito.repository.CitaRepository;
import com.ServerCircuito.repository.ReciboRepository; // Import ReciboRepository
import com.ServerCircuito.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID; // Import UUID for generating unique codes
import java.util.stream.Collectors;

@Service
public class CitaService {

    

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReciboRepository reciboRepository; // Inject ReciboRepository

    public List<LocalTime> getAvailableTimeSlots(Long profesorId, LocalDate date) {
        LocalDateTime now = LocalDateTime.now(java.time.ZoneId.of("America/Lima"));
        LocalDateTime startOfQueryDay = date.atStartOfDay(); // Start of the day for query range (00:00:00)
        LocalDateTime endOfQueryDay = date.atTime(23, 59, 59); // End of the day for query range (23:59:59)

        List<Cita> bookedCitas = citaRepository.findByProfesorIdAndFechaHoraInicioBetween(profesorId, startOfQueryDay, endOfQueryDay);
        List<Cita> activeBookedCitas = bookedCitas.stream()
                .filter(cita -> cita.getEstado() != EstadoCita.CANCELADO)
                .collect(Collectors.toList());

        List<LocalTime> availableSlots = new ArrayList<>();

        for (int hour = 8; hour <= 19; hour++) { // Iterate from 8 AM to 7 PM inclusive (max 7 PM slot)
            LocalDateTime slotDateTime = date.atTime(hour, 0);

            // Only add slots that are in the future relative to the current time
            if (date.isEqual(now.toLocalDate()) && slotDateTime.isBefore(now)) {
                continue; // Skip past hours for the current day
            }

            LocalTime slotTime = slotDateTime.toLocalTime();
            boolean isBooked = false;
            for (Cita cita : activeBookedCitas) {
                if (cita.getFechaHoraInicio().toLocalTime().equals(slotTime)) {
                    isBooked = true;
                    break;
                }
            }
            if (!isBooked) {
                availableSlots.add(slotTime);
            }
        }
        return availableSlots;
    }

    @Transactional
    public CitaDto bookCita(CitaDto citaDto) {
        User alumno = userRepository.findById(citaDto.getAlumnoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alumno not found"));
        User profesor = userRepository.findById(citaDto.getProfesorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesor not found"));

        // Convert UTC to Lima time
        LocalDateTime fechaHoraInicioUTC = citaDto.getFechaHoraInicio();
        LocalDateTime fechaHoraInicioLima = fechaHoraInicioUTC.atZone(java.time.ZoneId.of("UTC"))
                .withZoneSameInstant(java.time.ZoneId.of("America/Lima")).toLocalDateTime();

        // Check if the slot is already booked
        if (citaRepository.existsByProfesorIdAndFechaHoraInicio(citaDto.getProfesorId(), fechaHoraInicioLima)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Time slot already booked for this professor.");
        }

        if (alumno.getHorasDisponibles() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not enough available hours to book this appointment.");
        }

        alumno.setHorasDisponibles(alumno.getHorasDisponibles() - 1);
        userRepository.save(alumno);

        Cita cita = new Cita();
        cita.setAlumno(alumno);
        cita.setProfesor(profesor);
        cita.setFechaHoraInicio(fechaHoraInicioLima);
        cita.setFechaHoraFin(fechaHoraInicioLima.plusHours(1)); // 1-hour appointment
        cita.setDetalles(citaDto.getDetalles());
        cita.setEstado(EstadoCita.PENDIENTE); // Initial state

        Cita savedCita = citaRepository.save(cita);

        // Create and save a new Receipt entry
        Recibo receipt = new Recibo();
        receipt.setCita(savedCita);
        receipt.setCodigoRecibo(generateUniqueReceiptCode()); // Generate and set receipt code for Receipt
        receipt.setFechaGeneracion(LocalDateTime.now());
        reciboRepository.save(receipt);

        return convertToDto(savedCita);
    }

    public CitaDto getCitaById(Long citaId) {
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita not found"));
        return convertToDto(cita);
    }

    @Transactional
    public CitaDto cancelCita(Long citaId) {
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita not found"));

        if (cita.getEstado() == EstadoCita.CANCELADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cita is already cancelled.");
        }

        User alumno = cita.getAlumno();
        alumno.setHorasDisponibles(alumno.getHorasDisponibles() + 1);
        userRepository.save(alumno);

        cita.setEstado(EstadoCita.CANCELADO);
        Cita cancelledCita = citaRepository.save(cita);
        return convertToDto(cancelledCita);
    }

    public List<CitaDto> getCitasByProfesor(Long profesorId) {
        return citaRepository.findByProfesorId(profesorId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<CitaDto> getCitasByAlumno(Long alumnoId) {
        return citaRepository.findByAlumnoId(alumnoId).stream()
                .map(this::convertToDto) // Ensure convertToDto is used to populate receiptCode
                .collect(Collectors.toList());
    }

    public CitaDto updateCitaStatus(Long citaId, EstadoCita newStatus) {
        Optional<Cita> citaOptional = citaRepository.findById(citaId);
        if (citaOptional.isEmpty()) {
            throw new RuntimeException("Cita not found");
        }
        Cita cita = citaOptional.get();
        cita.setEstado(newStatus);
        Cita updatedCita = citaRepository.save(cita);
        return convertToDto(updatedCita);
    }

    private CitaDto convertToDto(Cita cita) {
        CitaDto dto = new CitaDto();
        dto.setId(cita.getId());
        dto.setAlumnoId(cita.getAlumno().getId());
        dto.setProfesorId(cita.getProfesor().getId());
        dto.setAlumno(cita.getAlumno()); // Set full Alumno User object
        dto.setProfesor(cita.getProfesor()); // Set full Profesor User object
        dto.setFechaHoraInicio(cita.getFechaHoraInicio());
        dto.setFechaHoraFin(cita.getFechaHoraFin());
        dto.setDetalles(cita.getDetalles());
        dto.setEstado(cita.getEstado());
        // Fetch receipt code from the associated Receipt entity if it exists
        reciboRepository.findByCita(cita).ifPresent(receipt -> dto.setReceiptCode(receipt.getCodigoRecibo()));
        return dto;
    }

    public String getReceiptCodeForCita(Long citaId) {
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita not found"));
        Recibo receipt = reciboRepository.findByCita(cita)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Receipt not found for this Cita"));
        return receipt.getCodigoRecibo();
    }

    private String generateUniqueReceiptCode() {
        // Generate a UUID and take the first 8 characters for a short code
        return "REC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
