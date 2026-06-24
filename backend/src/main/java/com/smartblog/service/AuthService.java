package com.smartblog.service;

import com.smartblog.dto.LoginRequest;
import com.smartblog.dto.RegisterRequest;

import java.util.Map;

public interface AuthService {
    Map<String, Object> register(RegisterRequest request);
    Map<String, Object> login(LoginRequest request);
}
