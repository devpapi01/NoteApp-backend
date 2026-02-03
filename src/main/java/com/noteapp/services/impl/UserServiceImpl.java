package com.noteapp.services.impl;

import com.noteapp.DTOs.AuthRequest;
import com.noteapp.DTOs.AuthResponse;
import com.noteapp.DTOs.UserDto;
import com.noteapp.entities.User;
import com.noteapp.exceptions.ResourceNotFoundException;
import com.noteapp.repository.UserRepository;
import com.noteapp.security.JwtUtil;
import com.noteapp.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;

   // @Autowired
    private final PasswordEncoder passwordEncoder;

//    @Autowired
    private final JwtUtil jwtUtil;

    public UserServiceImpl(PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public AuthResponse register(AuthRequest request) {
        if (userRepository.existsByEmail(request.getEmail())){
            throw  new IllegalArgumentException("Erreur d'inscription");
        }
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user= userRepository.save(user);
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getEmail());
        String refreshToken= jwtUtil.generateRefreshToken(user.getId());
        UserDto userDto= new UserDto(user.getId(), user.getEmail(),user.getCreatedAt());

        return new AuthResponse(accessToken,refreshToken,userDto);
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Email ou mot de passe invalide"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ResourceNotFoundException("Email ou mot de passe invalide");
        }

        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        UserDto userDto = new UserDto(user.getId(), user.getEmail(), user.getCreatedAt());

        return new AuthResponse(accessToken, refreshToken, userDto);
    }

    @Override
    public AuthResponse refresh(String refreshToken) {
        if (!jwtUtil.isTokenValid(refreshToken) || jwtUtil.isTokenExpired(refreshToken)) {
            throw new IllegalArgumentException("Token invalide");
        }

        var userId = jwtUtil.extractUserId(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));

        String newAccessToken = jwtUtil.generateAccessToken(user.getId(), user.getEmail());
        String newRefreshToken = jwtUtil.generateRefreshToken(user.getId());

        UserDto userDto = new UserDto(user.getId(), user.getEmail(), user.getCreatedAt());

        return new AuthResponse(newAccessToken, newRefreshToken, userDto);
    }
}
