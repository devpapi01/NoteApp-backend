package com.noteapp.services.impl;

import com.noteapp.DTOs.AuthRequest;
import com.noteapp.DTOs.AuthResponse;
import com.noteapp.repository.UserRepository;
import com.noteapp.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;
    @Override
    public AuthResponse register(AuthRequest request) {
        return null;
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        return null;
    }

    @Override
    public AuthResponse refresh(String refreshToken) {
        return null;
    }
}
