package com.ServerCircuito.controller.admin;

import com.ServerCircuito.dto.SignupRequest;
import com.ServerCircuito.dto.UserDto;
import com.ServerCircuito.enums.UserRole;
import com.ServerCircuito.model.User;
import com.ServerCircuito.repository.UserRepository;
import com.ServerCircuito.service.auth.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/alumnos")
public class AdminAlumnoController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthService authService;

    @GetMapping
    public ResponseEntity<List<User>> getAllAlumnos() {
        List<User> alumnos = userRepository.findByUserRole(UserRole.ALUMNO);
        return new ResponseEntity<>(alumnos, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<UserDto> createAlumno(@RequestBody SignupRequest signupRequest) {
        UserDto createdUser = authService.createUser(signupRequest);
        if (createdUser == null) return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateAlumno(@PathVariable Long id, @RequestBody UserDto userDto) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            User existingUser = optionalUser.get();
            existingUser.updateFromDto(userDto);
            // No se actualiza la contraseña aquí por seguridad, se haría en un endpoint separado
            return new ResponseEntity<>(userRepository.save(existingUser), HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAlumno(@PathVariable Long id) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            userRepository.deleteById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
