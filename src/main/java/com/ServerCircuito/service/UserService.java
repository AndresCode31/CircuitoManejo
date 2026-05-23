package com.ServerCircuito.service;

import com.ServerCircuito.dto.UserHoursUpdateDto;
import com.ServerCircuito.model.User;
import com.ServerCircuito.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User addHoursToUser(UserHoursUpdateDto userHoursUpdateDto) {
        Optional<User> optionalUser = userRepository.findById(userHoursUpdateDto.getUserId());
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.setHorasDisponibles(user.getHorasDisponibles() + userHoursUpdateDto.getHoursToAdd());
            return userRepository.save(user);
        }
        return null;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with ID: " + id));
    }

    /**
     * Get user by email address
     */
    public User getUserByEmail(String email) {
        return userRepository.findFirstByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with email: " + email));
    }
}
