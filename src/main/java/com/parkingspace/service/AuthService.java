package com.parkingspace.service;

import com.parkingspace.dto.request.LoginRequest;
import com.parkingspace.dto.request.RegisterRequest;
import com.parkingspace.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
