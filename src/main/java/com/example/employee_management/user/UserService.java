package com.example.employee_management.user;

import java.nio.charset.StandardCharsets;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.employee_management.auth.RegisterRequest;
import com.example.employee_management.common.BusinessException;
import com.example.employee_management.common.ErrorCode;

@Service
public class UserService {

    private static final int MAX_PASSWORD_BYTES = 72;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(RegisterRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length
                > MAX_PASSWORD_BYTES) {
            throw new BusinessException(ErrorCode.PASSWORD_TOO_LONG);
        }
        String username = request.username().trim();

        if (userRepository.existsByUsername(username)) {
            throw new BusinessException(ErrorCode.USERNAME_ALREADY_EXISTS);
        }

        String passwordHash = passwordEncoder.encode(request.password());

        User user = new User(username, passwordHash, Role.USER);

        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            if (userRepository.existsByUsername(username)) {
                throw new BusinessException(ErrorCode.USERNAME_ALREADY_EXISTS);
            }

            throw exception;
        }
    }
}
