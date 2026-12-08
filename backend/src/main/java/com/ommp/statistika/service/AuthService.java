package com.ommp.statistika.service;

import com.ommp.statistika.dto.AuthResponse;
import com.ommp.statistika.dto.CompteInfo;
import com.ommp.statistika.dto.LoginRequest;
import com.ommp.statistika.dto.RefreshRequest;

import java.util.List;

public interface AuthService {
    List<CompteInfo> getComptes();
    AuthResponse login(LoginRequest loginRequest);
    AuthResponse refreshToken(RefreshRequest refreshRequest);
    void logout(RefreshRequest refreshRequest);
}
