package com.ServerCircuito.controller.admin;

import com.ServerCircuito.dto.UserDto;
import com.ServerCircuito.enums.UserRole;
import com.ServerCircuito.model.User;
import com.ServerCircuito.service.auth.AuthService;
import com.ServerCircuito.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/profesores")
public class AdminProfesorController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthService authService;

    @GetMapping
    public ResponseEntity<List<User>> getAllProfesores() {
        List<User> profesores = userRepository.findByUserRole(UserRole.PROFESOR);
        return new ResponseEntity<>(profesores, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<Object> createProfesor(@RequestBody UserDto userDto) {
        String validationError = validateProfesor(userDto);
        if (validationError != null) {
            return ResponseEntity.badRequest().body(validationError);
        }

        userDto.setUserRole(UserRole.PROFESOR);
        UserDto createdUser = authService.createProfesor(userDto);
        if (createdUser == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("No se pudo crear el profesor.");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    private String validateProfesor(UserDto userDto) {
        if (userDto.getEmail() == null || userDto.getEmail().isBlank()) {
            return "El correo es obligatorio.";
        }
        if (!userDto.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return "El correo debe ser válido.";
        }
        if (userDto.getNombre() == null || userDto.getNombre().isBlank()) {
            return "El nombre es obligatorio.";
        }
        if (userDto.getApellido() == null || userDto.getApellido().isBlank()) {
            return "El apellido es obligatorio.";
        }
        if (userDto.getPassword() == null || userDto.getPassword().length() < 8) {
            return "La contraseña debe tener al menos 8 caracteres.";
        }
        if (userDto.getDocumentType() == null || userDto.getDocumentType().isBlank()) {
            return "El tipo de documento es obligatorio.";
        }
        if (userDto.getDocumentNumber() == null || userDto.getDocumentNumber().isBlank()) {
            return "El número de documento es obligatorio.";
        }
        if ("DNI".equalsIgnoreCase(userDto.getDocumentType()) &&
                !userDto.getDocumentNumber().matches("^[0-9]{8}$")) {
            return "DNI debe tener exactamente 8 dígitos.";
        }
        if (userDto.getPhone() == null || !userDto.getPhone().matches("^[0-9]{7,15}$")) {
            return "El teléfono debe tener entre 7 y 15 dígitos.";
        }
        if (userDto.getDateOfBirth() == null) {
            return "La fecha de nacimiento es obligatoria.";
        }
        return null;
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateProfesor(@PathVariable Long id, @RequestBody UserDto userDto) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            User existingUser = optionalUser.get();
            existingUser.setEmail(userDto.getEmail());
            existingUser.setNombre(userDto.getNombre());
            existingUser.setApellido(userDto.getApellido());
            // No se actualiza la contraseña aquí por seguridad, se haría en un endpoint separado
            return new ResponseEntity<>(userRepository.save(existingUser), HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfesor(@PathVariable Long id) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            userRepository.deleteById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
