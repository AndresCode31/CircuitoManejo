package com.ServerCircuito.service.auth;

import com.ServerCircuito.dto.PasswordChangeDto;
import com.ServerCircuito.dto.SignupRequest;
import com.ServerCircuito.dto.UserDto;

public interface AuthService {
    public UserDto createUser(SignupRequest signupRequest);
    public Boolean hasUserWithEmail(String email);
    public UserDto createProfesor(UserDto userDto);
    public UserDto updateProfile(Long id, UserDto userDto);
    public Boolean changePassword(Long id, PasswordChangeDto passwordChangeDto);
    public UserDto getUserById(Long id);
}
