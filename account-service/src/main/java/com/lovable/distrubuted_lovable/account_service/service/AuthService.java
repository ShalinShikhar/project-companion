package com.lovable.distrubuted_lovable.account_service.service;


import com.lovable.distrubuted_lovable.account_service.dto.auth.AuthResponse;
import com.lovable.distrubuted_lovable.account_service.dto.auth.LoginRequest;
import com.lovable.distrubuted_lovable.account_service.dto.auth.SignUpRequest;

public interface AuthService {
    AuthResponse signup(SignUpRequest request);

   AuthResponse login(LoginRequest request);
}
