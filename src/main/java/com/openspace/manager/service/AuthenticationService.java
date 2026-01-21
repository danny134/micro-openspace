package com.openspace.manager.service;

import com.openspace.manager.config.JwtService;
import com.openspace.manager.dto.AuthRequest;
import com.openspace.manager.dto.AuthResponse;
import com.openspace.manager.model.User;
import com.openspace.manager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@lombok.extern.slf4j.Slf4j
public class AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(AuthRequest request) {
        log.info("Registration attempt for: {}", request.email()); // Human logging
        
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.CONFLICT, "Email already exists"
            );
        }
        
        User.Role role = User.Role.USER;
        if (request.role() != null) {
            try {
                role = User.Role.valueOf(request.role().toUpperCase());
            } catch (IllegalArgumentException e) {
                role = User.Role.USER;
            }
        }

        var user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(role)
                .build();
        userRepository.save(user);
        var jwtToken = jwtService.generateToken(user);
        
        return new AuthResponse(
            jwtToken, 
            user.getId(), 
            user.getEmail(), 
            user.getRole().name(), 
            user.getCompany() != null ? user.getCompany().getId() : null
        );
    }

    public AuthResponse authenticate(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );
        var user = userRepository.findByEmail(request.email())
                .orElseThrow();
        var jwtToken = jwtService.generateToken(user);
        
        return new AuthResponse(
            jwtToken, 
            user.getId(), 
            user.getEmail(), 
            user.getRole().name(), 
            user.getCompany() != null ? user.getCompany().getId() : null
        );
    }
}
