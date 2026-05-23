package com.ServerCircuito.service.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ServerCircuito.dto.PasswordChangeDto;
import com.ServerCircuito.dto.SignupRequest;
import com.ServerCircuito.dto.UserDto;
import com.ServerCircuito.enums.UserRole;
import com.ServerCircuito.model.User;
import com.ServerCircuito.repository.UserRepository;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.Base64;

import jakarta.annotation.PostConstruct;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder bCryptPasswordEncoder;

    @Override
    public UserDto createUser(SignupRequest signupRequest) {
        User user = new User();
        user.setEmail(signupRequest.getEmail());
        user.setNombre(signupRequest.getNombre());
        user.setApellido(signupRequest.getApellido());
        user.setAddress(signupRequest.getAddress());
        user.setPhone(signupRequest.getPhone());
        user.setDocumentType(signupRequest.getDocumentType());
        user.setDocumentNumber(signupRequest.getDocumentNumber());
        try {
            user.setDateOfBirth(LocalDate.parse(signupRequest.getDateOfBirth()));
        } catch (DateTimeParseException e) {
            // Handle parsing error, e.g., log it or throw a custom exception
            System.err.println("Error parsing date of birth: " + signupRequest.getDateOfBirth());
        }
        user.setPassword(bCryptPasswordEncoder.encode(signupRequest.getPassword()));
        user.setUserRole(UserRole.ALUMNO);
        User createUser = userRepository.save(user);

        UserDto userDto = new UserDto();
        userDto.setId(createUser.getId());
        userDto.setEmail(createUser.getEmail());
        userDto.setNombre(createUser.getNombre());
        userDto.setApellido(createUser.getApellido());
        userDto.setAddress(createUser.getAddress());
        userDto.setPhone(createUser.getPhone());
        userDto.setDocumentType(createUser.getDocumentType());
        userDto.setDocumentNumber(createUser.getDocumentNumber());
        userDto.setDateOfBirth(createUser.getDateOfBirth());
        userDto.setUserRole(createUser.getUserRole());
        userDto.setHorasDisponibles(createUser.getHorasDisponibles());
        return userDto;
    }

    @Override
    public UserDto createProfesor(UserDto userDto) {
        User user = new User();
        user.setEmail(userDto.getEmail());
        user.setNombre(userDto.getNombre());
        user.setApellido(userDto.getApellido());
        user.setAddress(userDto.getAddress());
        user.setPhone(userDto.getPhone());
        user.setDocumentType(userDto.getDocumentType());
        user.setDocumentNumber(userDto.getDocumentNumber());
        user.setDateOfBirth(userDto.getDateOfBirth());
        user.setPassword(bCryptPasswordEncoder.encode(userDto.getPassword()));
        user.setUserRole(UserRole.PROFESOR);
        User createdProfesor = userRepository.save(user);

        UserDto createdProfesorDto = new UserDto();
        createdProfesorDto.setId(createdProfesor.getId());
        createdProfesorDto.setEmail(createdProfesor.getEmail());
        createdProfesorDto.setNombre(createdProfesor.getNombre());
        createdProfesorDto.setApellido(createdProfesor.getApellido());
        createdProfesorDto.setAddress(createdProfesor.getAddress());
        createdProfesorDto.setPhone(createdProfesor.getPhone());
        createdProfesorDto.setDocumentType(createdProfesor.getDocumentType());
        createdProfesorDto.setDocumentNumber(createdProfesor.getDocumentNumber());
        createdProfesorDto.setDateOfBirth(createdProfesor.getDateOfBirth());
        createdProfesorDto.setUserRole(createdProfesor.getUserRole());
        createdProfesorDto.setHorasDisponibles(createdProfesor.getHorasDisponibles());
        if (createdProfesor.getImg() != null) {
            createdProfesorDto.setImg(Base64.getEncoder().encodeToString(createdProfesor.getImg()));
        }
        return createdProfesorDto;
    }

    @Override
    public Boolean hasUserWithEmail(String email) {
        return userRepository.findFirstByEmail(email).isPresent();
    }

    @PostConstruct
    public void createAdminAccount() {
        User adminAccount = userRepository.findByUserRole(UserRole.ADMIN).stream().findFirst().orElse(null);
        if (null == adminAccount) {
            User user = new User();
            user.setEmail("admin@circuito.com");
            user.setNombre("admin");
            user.setApellido("admin");
            user.setAddress("admin address");
            user.setPhone("123456789");
            user.setDocumentType("DNI");
            user.setDocumentNumber("12345678");
            user.setDateOfBirth(LocalDate.of(1990, 1, 1));
            user.setUserRole(UserRole.ADMIN);
            user.setPassword(bCryptPasswordEncoder.encode("admin"));
            userRepository.save(user);
        }
    }

    @Override
    public UserDto updateProfile(Long id, UserDto userDto) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.updateFromDto(userDto);
            User updatedUser = userRepository.save(user);
            UserDto updatedUserDto = new UserDto();
            updatedUserDto.setId(updatedUser.getId());
            updatedUserDto.setEmail(updatedUser.getEmail());
            updatedUserDto.setNombre(updatedUser.getNombre());
            updatedUserDto.setApellido(updatedUser.getApellido());
            updatedUserDto.setAddress(updatedUser.getAddress());
            updatedUserDto.setPhone(updatedUser.getPhone());
            updatedUserDto.setDocumentType(updatedUser.getDocumentType());
            updatedUserDto.setDocumentNumber(updatedUser.getDocumentNumber());
            updatedUserDto.setDateOfBirth(updatedUser.getDateOfBirth());
            updatedUserDto.setUserRole(updatedUser.getUserRole());
            updatedUserDto.setHorasDisponibles(updatedUser.getHorasDisponibles());
            if (updatedUser.getImg() != null) {
                updatedUserDto.setImg(Base64.getEncoder().encodeToString(updatedUser.getImg()));
            }
            return updatedUserDto;
        }
        return null;
    }

    @Override
    public Boolean changePassword(Long id, PasswordChangeDto passwordChangeDto) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            if (bCryptPasswordEncoder.matches(passwordChangeDto.getOldPassword(), user.getPassword())) {
                user.setPassword(bCryptPasswordEncoder.encode(passwordChangeDto.getNewPassword()));
                userRepository.save(user);
                return true;
            }
        }
        return false;
    }

    @Override
    public UserDto getUserById(Long id) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            UserDto userDto = new UserDto();
            userDto.setId(user.getId());
            userDto.setEmail(user.getEmail());
            userDto.setNombre(user.getNombre());
            userDto.setApellido(user.getApellido());
            userDto.setAddress(user.getAddress());
            userDto.setPhone(user.getPhone());
            userDto.setDocumentType(user.getDocumentType());
            userDto.setDocumentNumber(user.getDocumentNumber());
            userDto.setDateOfBirth(user.getDateOfBirth());
            userDto.setUserRole(user.getUserRole());
            userDto.setHorasDisponibles(user.getHorasDisponibles());
            if (user.getImg() != null) {
                userDto.setImg(Base64.getEncoder().encodeToString(user.getImg()));
            }
            return userDto;
        }
        return null;
    }
}
