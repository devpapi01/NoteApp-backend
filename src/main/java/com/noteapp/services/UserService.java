package com.noteapp.services;

import com.noteapp.DTOs.AuthRequest;
import com.noteapp.DTOs.AuthResponse;

public interface UserService {
    public AuthResponse register(AuthRequest request);
    public AuthResponse login(AuthRequest request);
    public AuthResponse refresh(String refreshToken);
}
